using System.Data;
using System.Net.Mail;
using System.Security.Cryptography;
using System.Text.Json;
using System.Text.RegularExpressions;
using EurekaBank.Contracts;
using Microsoft.AspNetCore.WebUtilities;
using Microsoft.Data.SqlClient;
using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.Caching.Memory;
using QRCoder;
namespace EurekaBank.Server;

/// <summary>Servicios del taller. Ningún cliente accede directamente a SQL Server.</summary>
public sealed class MashupService(EurekaDbContext db,IHttpClientFactory clients,IMemoryCache cache,IConfiguration config) {
 private User? User(string token)=>BankSecurity.Authorize(db,token);
 private static ServiceResult<T> Fail<T>(string code,string message)=>ServiceResult<T>.Fail(code,message);
 private static ServiceResult<T> Auth<T>()=>Fail<T>("AUTH","La sesión es inválida o ha expirado.");
 private static ServiceResult<T> Denied<T>()=>Fail<T>("FORBIDDEN","No tienes permiso para esta operación.");

 public ServiceResult<List<AgencyDto>> GetAgencies()=>ServiceResult<List<AgencyDto>>.Success(db.Agencies.AsNoTracking()
  .Where(a=>a.Estado=="ACTIVA"&&a.Latitud>=-90&&a.Latitud<=90&&a.Longitud>=-180&&a.Longitud<=180).OrderBy(a=>a.Nombre)
  .Select(a=>new AgencyDto{Id=a.Id,Codigo=a.Codigo,Nombre=a.Nombre,Direccion=a.Direccion,Ciudad=a.Ciudad,Provincia=a.Provincia,Telefono=a.Telefono,Horario=a.Horario,Servicios=a.Servicios,Latitud=(double)a.Latitud,Longitud=(double)a.Longitud}).ToList());

 public async Task<ServiceResult<ConversionDto>> Convert(ConversionRequest request) {
  BankRules.Normalize(request);
  if(User(request.Token)==null)return Auth<ConversionDto>();
  string from=request.From.Trim().ToUpperInvariant(),to=request.To.Trim().ToUpperInvariant();
  if(request.Amount<0||request.Amount>BankRules.Maximum||!Regex.IsMatch(from,"^[A-Z]{3}$")||!Regex.IsMatch(to,"^[A-Z]{3}$"))return Fail<ConversionDto>("VALIDATION","Revisa el importe y los códigos de moneda.");
  decimal rate=1;string date=DateTime.UtcNow.ToString("yyyy-MM-dd");
  if(from!=to)try {
   var reference=await cache.GetOrCreateAsync($"fx:{from}:{to}",async entry=>{
    entry.AbsoluteExpirationRelativeToNow=TimeSpan.FromMinutes(5);
    using var response=await clients.CreateClient("Frankfurter").GetAsync($"rates?base={from}&quotes={to}&providers=ECB");
    if(response.StatusCode is System.Net.HttpStatusCode.NotFound or System.Net.HttpStatusCode.BadRequest or System.Net.HttpStatusCode.UnprocessableEntity)throw new UnsupportedCurrency();
    response.EnsureSuccessStatusCode();using var json=JsonDocument.Parse(await response.Content.ReadAsStringAsync());
    var rows=json.RootElement;if(rows.ValueKind!=JsonValueKind.Array||rows.GetArrayLength()==0)throw new UnsupportedCurrency();
    var row=rows[0];var value=row.GetProperty("rate").GetDecimal();if(value<=0||value>1000000m)throw new JsonException("Cotización inválida.");
    return new Rate(value,row.GetProperty("date").GetString()??date);
   });
   rate=reference!.Value;date=reference.Date;
  }catch(UnsupportedCurrency){return Fail<ConversionDto>("VALIDATION","La moneda solicitada no está disponible en el proveedor.");}
   catch(Exception e)when(e is HttpRequestException or TaskCanceledException or JsonException or KeyNotFoundException or InvalidOperationException or FormatException){return Fail<ConversionDto>("PROVIDER","No se pudo obtener la cotización. Intenta nuevamente.");}
  return ServiceResult<ConversionDto>.Success(new ConversionDto{Amount=request.Amount,From=from,To=to,Rate=rate,Result=decimal.Round(request.Amount*rate,2,MidpointRounding.AwayFromZero),Date=date},"Conversión informativa; los saldos no se modifican.");
 }
 private sealed record Rate(decimal Value,string Date);
 private sealed class UnsupportedCurrency:Exception {}

 public ServiceResult<List<MerchantDto>> GetMerchants(TokenRequest request) {
  BankRules.Normalize(request);
  var user=User(request.Token);if(user==null)return Auth<List<MerchantDto>>();if(!BankSecurity.IsAdmin(user))return Denied<List<MerchantDto>>();
  return ServiceResult<List<MerchantDto>>.Success(db.Merchants.AsNoTracking().OrderBy(m=>m.Name).ToList().Select(MerchantDto).ToList());
 }
 public async Task<ServiceResult<MerchantDto>> CreateMerchant(MerchantRequest request) {
  BankRules.Normalize(request);
  var user=User(request.Token);if(user==null)return Auth<MerchantDto>();if(!BankSecurity.IsAdmin(user))return Denied<MerchantDto>();
  if(string.IsNullOrWhiteSpace(request.Name)||request.Name.Trim().Length>120||!Regex.IsMatch(request.TaxId,"^[0-9]{10,20}$")||request.Address.Length>255||request.Phone.Length>36||request.Email.Length>254)return Fail<MerchantDto>("VALIDATION","Revisa nombre, RUC y datos del comercio.");
  if(!EmailValid(request.Email))return Fail<MerchantDto>("VALIDATION","El correo del comercio no es válido.");
  var account=await db.Accounts.AsNoTracking().SingleOrDefaultAsync(a=>a.Number==request.ReceiverNumber||a.Id==request.ReceiverNumber);
  if(account==null||account.Status!="ACTIVA")return Fail<MerchantDto>("ACCOUNT","Selecciona una cuenta receptora activa.");
  if(await db.Merchants.AnyAsync(m=>m.TaxId==request.TaxId||m.ReceiverAccountId==account.Id))return Fail<MerchantDto>("CONFLICT","El RUC o la cuenta receptora ya están asignados a un comercio.");
  var merchant=new Merchant{Name=request.Name.Trim(),TaxId=request.TaxId,ReceiverAccountId=account.Id,Address=request.Address.Trim(),Phone=request.Phone.Trim(),Email=request.Email.Trim()};
  db.Merchants.Add(merchant);
  try{await db.SaveChangesAsync();return ServiceResult<MerchantDto>.Success(MerchantDto(merchant),"Comercio registrado.");}
  catch(DbUpdateException e)when(IsUnique(e)){db.ChangeTracker.Clear();return Fail<MerchantDto>("CONFLICT","El RUC o la cuenta ya fueron registrados.");}
 }
 private MerchantDto MerchantDto(Merchant m)=>new(){Id=m.Id,Name=m.Name,TaxId=m.TaxId,ReceiverNumber=db.Accounts.AsNoTracking().Where(a=>a.Id==m.ReceiverAccountId).Select(a=>a.Number).Single(),Active=m.Active,Address=m.Address,Phone=m.Phone,Email=m.Email};

 public async Task<ServiceResult<QrDto>> CreateQr(CreateQrRequest request) {
  BankRules.Normalize(request);
  var user=User(request.Token);if(user==null)return Auth<QrDto>();if(!BankSecurity.IsAdmin(user))return Denied<QrDto>();
  int minutes=request.Minutes==0?10:request.Minutes;
  if(!BankRules.Money(request.Amount)||minutes is <1 or >1440)return Fail<QrDto>("VALIDATION","El importe debe ser positivo, con dos decimales; vigencia entre 1 y 1440 minutos.");
  var merchant=await db.Merchants.AsNoTracking().SingleOrDefaultAsync(m=>m.Id==request.MerchantId);
  if(merchant==null||!merchant.Active||!await db.Accounts.AnyAsync(a=>a.Id==merchant.ReceiverAccountId&&a.Status=="ACTIVA"))return Fail<QrDto>("ACCOUNT","El comercio o su cuenta no están activos.");
  var qr=new QrRequest{MerchantId=merchant.Id,Amount=request.Amount,Token=System.Convert.ToHexString(RandomNumberGenerator.GetBytes(32)),ExpiresAt=DateTime.UtcNow.AddMinutes(minutes)};
  db.QrRequests.Add(qr);await db.SaveChangesAsync();return ServiceResult<QrDto>.Success(QrDto(qr,true),"Solicitud QR generada; es válida para un solo pago.");
 }
 public ServiceResult<List<QrDto>> ListQrRequests(TokenRequest request) {
  BankRules.Normalize(request);
  var user=User(request.Token);if(user==null)return Auth<List<QrDto>>();if(!BankSecurity.IsAdmin(user))return Denied<List<QrDto>>();
  return ServiceResult<List<QrDto>>.Success(db.QrRequests.AsNoTracking().OrderByDescending(q=>q.CreatedAt).Take(100).ToList().Select(q=>QrDto(q,true)).ToList());
 }
 public ServiceResult<QrDto> ResolveQr(QrQuery request) {
  BankRules.Normalize(request);
  if(User(request.Token)==null)return Auth<QrDto>();var token=Normalize(request.QrToken);if(token==null)return Fail<QrDto>("VALIDATION","El código no es un QR de pago válido de EurekaBank.");
  var qr=db.QrRequests.AsNoTracking().SingleOrDefault(q=>q.Token==token);if(qr==null)return Fail<QrDto>("NOT_FOUND","El código QR no existe.");
  var error=ValidateQr(qr);return error==null?ServiceResult<QrDto>.Success(QrDto(qr,false)):Fail<QrDto>(error.Value.Code,error.Value.Message);
 }
 public async Task<ServiceResult<QrDto>> RevokeQr(QrQuery request) {
  BankRules.Normalize(request);
  var user=User(request.Token);if(user==null)return Auth<QrDto>();if(!BankSecurity.IsAdmin(user))return Denied<QrDto>();var token=Normalize(request.QrToken);
  var qr=await db.QrRequests.SingleOrDefaultAsync(q=>q.Token==token);if(qr==null)return Fail<QrDto>("NOT_FOUND","La solicitud QR no existe.");
  if(qr.Status=="PAGADA")return Fail<QrDto>("CONFLICT","La solicitud ya se pagó. Usa la anulación del pago.");
  qr.Status="REVOCADA";await db.SaveChangesAsync();return ServiceResult<QrDto>.Success(QrDto(qr,false),"Solicitud revocada.");
 }
 private (string Code,string Message)? ValidateQr(QrRequest q,bool checkReceiver=true) {
  if(q.Status!="PENDIENTE")return("CONFLICT",q.Status=="PAGADA"?"Esta solicitud QR ya fue pagada.":"La solicitud QR está revocada.");
  if(q.ExpiresAt<=DateTime.UtcNow)return("EXPIRED","El código QR ha expirado.");
  var m=db.Merchants.AsNoTracking().SingleOrDefault(m=>m.Id==q.MerchantId);
  if(m==null||!m.Active||(checkReceiver&&!db.Accounts.Any(a=>a.Id==m.ReceiverAccountId&&a.Status=="ACTIVA")))return("ACCOUNT","El comercio o su cuenta receptora no están activos.");
  return null;
 }
 private string? Normalize(string raw) {
  var token=(raw??"").Trim();
  if(Uri.TryCreate(token,UriKind.Absolute,out var url)){
   var origins=(config["QR_ALLOWED_ORIGINS"]??"").Split(',',StringSplitOptions.TrimEntries|StringSplitOptions.RemoveEmptyEntries).Append(config["PUBLIC_WEB_URL"]??"");
   if(!string.IsNullOrEmpty(url.UserInfo)||!string.IsNullOrEmpty(url.Fragment)||!origins.Any(o=>Uri.TryCreate(o,UriKind.Absolute,out var candidate)&&candidate.GetLeftPart(UriPartial.Authority).Equals(url.GetLeftPart(UriPartial.Authority),StringComparison.OrdinalIgnoreCase))||!url.AbsolutePath.TrimEnd('/').Equals("/Bank/Qr",StringComparison.OrdinalIgnoreCase))return null;
   var values=QueryHelpers.ParseQuery(url.Query);if(!values.TryGetValue("token",out var found)||found.Count!=1)return null;token=found[0]??"";
  }
  return Regex.IsMatch(token,"^[a-fA-F0-9]{64}$")?token.ToUpperInvariant():null;
 }
 private QrDto QrDto(QrRequest q,bool image) {
  var m=db.Merchants.AsNoTracking().Single(x=>x.Id==q.MerchantId);var number=db.Accounts.AsNoTracking().Where(a=>a.Id==m.ReceiverAccountId).Select(a=>a.Number).Single();
  var content=$"{(config["PUBLIC_WEB_URL"]??"http://localhost:5141").TrimEnd('/')}/Bank/Qr?token={q.Token}";
  var dto=new QrDto{Id=q.Id,QrToken=q.Token,Merchant=m.Name,ReceiverMasked="••••••"+number[^4..],Amount=q.Amount,Currency=q.Currency,ExpiresAt=DateTime.SpecifyKind(q.ExpiresAt,DateTimeKind.Utc),Status=q.Status=="PENDIENTE"&&q.ExpiresAt<=DateTime.UtcNow?"VENCIDA":q.Status,Content=content};
  if(image){using var generator=new QRCodeGenerator();using var data=generator.CreateQrCode(content,QRCodeGenerator.ECCLevel.Q);using var png=new PngByteQRCode(data);dto.ImageBase64=System.Convert.ToBase64String(png.GetGraphic(8));}
  return dto;
 }

 public async Task<ServiceResult<PaymentDto>> PayQr(PayQrRequest request) {
  BankRules.Normalize(request);
  var user=User(request.Token);if(user==null)return Auth<PaymentDto>();var qrToken=Normalize(request.QrToken);var key=request.IdempotencyKey.Trim().ToLowerInvariant();
  if(qrToken==null||string.IsNullOrWhiteSpace(key)||key.Length>64||string.IsNullOrWhiteSpace(request.SourceNumber))return Fail<PaymentDto>("VALIDATION","Revisa el QR, la cuenta de origen y la clave de la operación.");
  var existing=await db.QrPayments.AsNoTracking().SingleOrDefaultAsync(p=>p.IdempotencyKey==key);
  if(existing!=null)return Existing(existing,user,qrToken,request.SourceNumber);
  await using var tx=await db.Database.BeginTransactionAsync(IsolationLevel.Serializable);
  try {
   var qr=await db.QrRequests.FromSqlInterpolated($"SELECT * FROM dbo.SOLICITUD_QR WITH (UPDLOCK,HOLDLOCK,ROWLOCK) WHERE Token={qrToken}").SingleOrDefaultAsync();
   if(qr==null)return Fail<PaymentDto>("NOT_FOUND","El QR no existe.");
   existing=await db.QrPayments.AsNoTracking().SingleOrDefaultAsync(p=>p.IdempotencyKey==key);if(existing!=null)return Existing(existing,user,qrToken,request.SourceNumber);
   var error=ValidateQr(qr,false);if(error!=null)return Fail<PaymentDto>(error.Value.Code,error.Value.Message);
   var merchant=await db.Merchants.AsNoTracking().SingleAsync(m=>m.Id==qr.MerchantId);
   var sourceId=await db.Accounts.FromSqlInterpolated($"SELECT * FROM dbo.CUENTA WITH (READUNCOMMITTED) WHERE CUENTA_NUMERO={request.SourceNumber} OR CUENTA_ID={request.SourceNumber}").AsNoTracking().Select(a=>a.Id).SingleOrDefaultAsync();
   if(sourceId==null||sourceId==merchant.ReceiverAccountId)return Fail<PaymentDto>("VALIDATION","Selecciona una cuenta de origen diferente de la receptora.");
   if(!await db.AccountOwners.AnyAsync(o=>o.AccountId==sourceId&&o.UserId==user.Id))return Denied<PaymentDto>();
   var locked=AccountLocks.ByIds(db,sourceId,merchant.ReceiverAccountId);var source=locked.SingleOrDefault(a=>a.Id==sourceId);var destination=locked.SingleOrDefault(a=>a.Id==merchant.ReceiverAccountId);
   if(source==null||destination==null||source.Status!="ACTIVA"||destination.Status!="ACTIVA")return Fail<PaymentDto>("ACCOUNT","Ambas cuentas deben estar activas.");
   if(source.Balance<qr.Amount)return Fail<PaymentDto>("FUNDS","La cuenta no tiene saldo suficiente.");
   if(destination.Balance>BankRules.Maximum-qr.Amount)return Fail<PaymentDto>("VALIDATION","El saldo receptor supera el límite permitido.");
   var sourceBefore=source.Balance;var destinationBefore=destination.Balance;source.Balance-=qr.Amount;destination.Balance+=qr.Amount;
   var payment=new QrPayment{Reference="QR-"+Guid.NewGuid().ToString("N").ToUpperInvariant(),RequestId=qr.Id,IdempotencyKey=key,UserId=user.Id,SourceAccountId=source.Id,DestinationAccountId=destination.Id,Amount=qr.Amount,SourceBalanceAfter=source.Balance};
   qr.Status="PAGADA";db.QrPayments.Add(payment);AddMovement(source,"PAGO_QR",qr.Amount,sourceBefore,user.UserName,payment.Reference);AddMovement(destination,"COBRO_QR",qr.Amount,destinationBefore,user.UserName,payment.Reference);
   await db.SaveChangesAsync();await tx.CommitAsync();return ServiceResult<PaymentDto>.Success(PaymentDto(payment),"Pago confirmado. Conserva tu comprobante.");
  }catch(DbUpdateException e)when(IsUnique(e)){
   await tx.RollbackAsync();db.ChangeTracker.Clear();var saved=await db.QrPayments.AsNoTracking().SingleOrDefaultAsync(p=>p.IdempotencyKey==key);
   return saved!=null?Existing(saved,user,qrToken,request.SourceNumber):Fail<PaymentDto>("CONFLICT","La solicitud ya fue pagada por otra operación.");
  }catch(DbUpdateConcurrencyException){await tx.RollbackAsync();db.ChangeTracker.Clear();return Fail<PaymentDto>("CONFLICT","La operación cambió. Consulta el historial antes de reintentar.");}
 }
 private ServiceResult<PaymentDto> Existing(QrPayment p,User user,string token,string source) {
  if(p.UserId!=user.Id)return Denied<PaymentDto>();
  var originalToken=db.QrRequests.AsNoTracking().Where(q=>q.Id==p.RequestId).Select(q=>q.Token).Single();var account=db.Accounts.AsNoTracking().Single(a=>a.Id==p.SourceAccountId);
  if(originalToken!=token||(source!=account.Number&&source!=account.Id))return Fail<PaymentDto>("CONFLICT","La clave ya se usó con otros datos. No se realizó otro cobro.");
  return ServiceResult<PaymentDto>.Success(PaymentDto(p),"La operación ya estaba registrada; no se repite el pago.");
 }
 public ServiceResult<List<PaymentDto>> GetPayments(TokenRequest request) {
  BankRules.Normalize(request);
  var user=User(request.Token);if(user==null)return Auth<List<PaymentDto>>();var query=db.QrPayments.AsNoTracking().AsQueryable();if(!BankSecurity.IsAdmin(user))query=query.Where(p=>p.UserId==user.Id);
  return ServiceResult<List<PaymentDto>>.Success(query.OrderByDescending(p=>p.CreatedAt).Take(200).ToList().Select(PaymentDto).ToList());
 }
 public ServiceResult<PaymentDto> GetPayment(PaymentQuery request) {
  BankRules.Normalize(request);
  var user=User(request.Token);if(user==null)return Auth<PaymentDto>();var p=db.QrPayments.AsNoTracking().SingleOrDefault(p=>p.Id==request.PaymentId||p.Reference==request.PaymentId);
  if(p==null)return Fail<PaymentDto>("NOT_FOUND","El pago no existe.");if(p.UserId!=user.Id&&!BankSecurity.IsAdmin(user))return Denied<PaymentDto>();return ServiceResult<PaymentDto>.Success(PaymentDto(p));
 }
 private PaymentDto PaymentDto(QrPayment p) {
  var qr=db.QrRequests.AsNoTracking().Single(q=>q.Id==p.RequestId);var merchant=db.Merchants.AsNoTracking().Single(m=>m.Id==qr.MerchantId);var account=db.Accounts.AsNoTracking().Single(a=>a.Id==p.SourceAccountId);
  return new PaymentDto{Id=p.Id,Reference=p.Reference,Merchant=merchant.Name,SourceNumber=account.Number,Amount=p.Amount,Currency=p.Currency,Status=p.Status,CreatedAt=DateTime.SpecifyKind(p.CreatedAt,DateTimeKind.Utc),BalanceAfter=p.SourceBalanceAfter};
 }
 public async Task<ServiceResult<PaymentDto>> ReversePayment(PaymentQuery request) {
  BankRules.Normalize(request);
  var user=User(request.Token);if(user==null)return Auth<PaymentDto>();if(!BankSecurity.IsAdmin(user))return Denied<PaymentDto>();
  await using var tx=await db.Database.BeginTransactionAsync(IsolationLevel.Serializable);
  var payment=await db.QrPayments.FromSqlInterpolated($"SELECT * FROM dbo.PAGO_QR WITH(UPDLOCK,HOLDLOCK,ROWLOCK) WHERE Id={request.PaymentId}").SingleOrDefaultAsync();
  if(payment==null)return Fail<PaymentDto>("NOT_FOUND","El pago no existe.");if(payment.Status=="ANULADO"){await tx.CommitAsync();return ServiceResult<PaymentDto>.Success(PaymentDto(payment),"El pago ya estaba anulado.");}
  if(payment.Status!="CONFIRMADO")return Fail<PaymentDto>("CONFLICT","El pago no se puede anular.");
  var locked=AccountLocks.ByIds(db,payment.SourceAccountId,payment.DestinationAccountId);var source=locked.Single(a=>a.Id==payment.SourceAccountId);var destination=locked.Single(a=>a.Id==payment.DestinationAccountId);
  if(source.Status!="ACTIVA"||destination.Status!="ACTIVA")return Fail<PaymentDto>("ACCOUNT","Las cuentas deben estar activas para la anulación.");
  if(destination.Balance<payment.Amount)return Fail<PaymentDto>("FUNDS","El receptor no tiene saldo suficiente para devolver el pago.");
  if(source.Balance>BankRules.Maximum-payment.Amount)return Fail<PaymentDto>("VALIDATION","La devolución supera el saldo máximo permitido.");
  var sourceBefore=source.Balance;var destinationBefore=destination.Balance;source.Balance+=payment.Amount;destination.Balance-=payment.Amount;
  AddMovement(source,"REVERSA_QR_INGRESO",payment.Amount,sourceBefore,user.UserName,payment.Reference);AddMovement(destination,"REVERSA_QR_RETIRO",payment.Amount,destinationBefore,user.UserName,payment.Reference);
  payment.Status="ANULADO";payment.CancelledAt=DateTime.UtcNow;await db.SaveChangesAsync();await tx.CommitAsync();return ServiceResult<PaymentDto>.Success(PaymentDto(payment),"Pago anulado y fondos devueltos.");
 }
 private void AddMovement(Account account,string type,decimal amount,decimal before,string author,string reference)=>db.Movements.Add(new Movement{Id=Guid.NewGuid().ToString(),AccountId=account.Id,Type=type,Amount=amount,BalanceBefore=before,BalanceAfter=account.Balance,CreatedBy=author,CreatedAt=DateTime.UtcNow,Description=reference});
 private static bool IsUnique(DbUpdateException e)=>e.InnerException is SqlException s&&s.Number is 2601 or 2627;
 private static bool EmailValid(string email){if(string.IsNullOrWhiteSpace(email))return true;return MailAddress.TryCreate(email,out var address)&&address.Address==email;}

 public ServiceResult<List<CustomerDetailsDto>> GetCustomerDetails(TokenRequest request) {
  BankRules.Normalize(request);
  var user=User(request.Token);if(user==null)return Auth<List<CustomerDetailsDto>>();if(!BankSecurity.IsAdmin(user))return Denied<List<CustomerDetailsDto>>();
  return ServiceResult<List<CustomerDetailsDto>>.Success(db.Users.AsNoTracking().Where(u=>u.Role!.Name=="CLIENTE").OrderBy(u=>u.FirstName).Select(u=>new CustomerDetailsDto{Id=u.Id,UserName=u.UserName,FirstName=u.FirstName,LastName=u.LastName,Phone=u.Phone,Email=u.Email,Identification=u.Identification}).ToList());
 }
 public async Task<ServiceResult<CustomerDetailsDto>> RegisterCustomer(CustomerWriteRequest request) {
  BankRules.Normalize(request);
  var user=User(request.Token);if(user==null)return Auth<CustomerDetailsDto>();if(!BankSecurity.IsAdmin(user))return Denied<CustomerDetailsDto>();
  if(!CustomerValid(request)||!Regex.IsMatch(request.UserName,"^[a-zA-Z0-9_.-]{3,36}$")||request.Password.Length is <8 or >128)return Fail<CustomerDetailsDto>("VALIDATION","Revisa los datos del cliente; la contraseña debe tener al menos ocho caracteres.");
  if(await db.Users.AnyAsync(u=>u.UserName==request.UserName||u.Identification==request.Identification))return Fail<CustomerDetailsDto>("CONFLICT","El usuario o la identificación ya están registrados.");
  var role=await db.Roles.SingleAsync(r=>r.Name=="CLIENTE");var customer=new User{Id=Guid.NewGuid().ToString(),RoleId=role.Id,FirstName=request.FirstName.Trim(),LastName=request.LastName.Trim(),UserName=request.UserName.Trim(),Phone=request.Phone.Trim(),Email=request.Email.Trim(),Identification=request.Identification.Trim()};customer.PasswordHash=PasswordSecurity.Hash(customer,request.Password);db.Users.Add(customer);
  try{await db.SaveChangesAsync();return ServiceResult<CustomerDetailsDto>.Success(CustomerDto(customer),"Cliente registrado.");}catch(DbUpdateException e)when(IsUnique(e)){db.ChangeTracker.Clear();return Fail<CustomerDetailsDto>("CONFLICT","El usuario o la identificación ya existen.");}
 }
 public async Task<ServiceResult<CustomerDetailsDto>> UpdateCustomer(CustomerWriteRequest request) {
  BankRules.Normalize(request);
  var user=User(request.Token);if(user==null)return Auth<CustomerDetailsDto>();if(!BankSecurity.IsAdmin(user))return Denied<CustomerDetailsDto>();if(!CustomerValid(request))return Fail<CustomerDetailsDto>("VALIDATION","Revisa los datos personales del cliente.");
  var customer=await db.Users.Include(u=>u.Role).SingleOrDefaultAsync(u=>u.Id==request.Id&&u.Role!.Name=="CLIENTE");if(customer==null)return Fail<CustomerDetailsDto>("NOT_FOUND","El cliente no existe.");
  if(await db.Users.AnyAsync(u=>u.Id!=customer.Id&&u.Identification==request.Identification))return Fail<CustomerDetailsDto>("CONFLICT","La identificación pertenece a otro cliente.");
  customer.FirstName=request.FirstName.Trim();customer.LastName=request.LastName.Trim();customer.Phone=request.Phone.Trim();customer.Email=request.Email.Trim();customer.Identification=request.Identification.Trim();await db.SaveChangesAsync();return ServiceResult<CustomerDetailsDto>.Success(CustomerDto(customer),"Datos del cliente actualizados.");
 }
 private static bool CustomerValid(CustomerWriteRequest r)=>!string.IsNullOrWhiteSpace(r.FirstName)&&r.FirstName.Length<=100&&!string.IsNullOrWhiteSpace(r.LastName)&&r.LastName.Length<=100&&r.Phone.Length<=36&&r.Email.Length<=254&&EmailValid(r.Email)&&Regex.IsMatch(r.Identification,"^[0-9]{6,20}$");
 private static CustomerDetailsDto CustomerDto(User u)=>new(){Id=u.Id,UserName=u.UserName,FirstName=u.FirstName,LastName=u.LastName,Phone=u.Phone,Email=u.Email,Identification=u.Identification};
}
