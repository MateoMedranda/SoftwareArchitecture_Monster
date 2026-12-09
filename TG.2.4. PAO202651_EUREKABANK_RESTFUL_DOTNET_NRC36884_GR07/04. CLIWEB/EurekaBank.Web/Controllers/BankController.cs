using System.Globalization;
using EurekaBank.Client;
using EurekaBank.Contracts;
using EurekaBank.Web.Models;
using Microsoft.AspNetCore.Mvc;
namespace EurekaBank.Web.Controllers;

[AutoValidateAntiforgeryToken]
public sealed class BankController(IHttpClientFactory factory):Controller {
 private string Token=>HttpContext.Session.GetString("Token")??"";
 private string Role=>HttpContext.Session.GetString("Role")??"VISITANTE";
 private bool SignedIn=>!string.IsNullOrWhiteSpace(Token);
 private bool Staff=>Role is "ADMIN"or"CAJERO";
 private bool Admin=>Role=="ADMIN";
 private EurekaBankRestClient Api=>new(factory.CreateClient("EurekaBankRest"));
 private IActionResult Access()=>RedirectToAction(nameof(Login));
 [HttpGet]public IActionResult Login()=>SignedIn?RedirectToAction(nameof(Panel)):View(new TallerViewModel());
 [HttpPost]public IActionResult Login(string userName,string password){
  if(string.IsNullOrWhiteSpace(userName)||string.IsNullOrWhiteSpace(password))return View(new TallerViewModel{Error="Ingresa tu usuario y contraseña."});
  try{using var api=Api;var result=api.Login(userName.Trim(),password);
   if(!result.Ok||result.Data==null)return View(new TallerViewModel{Error=result.Message});
   HttpContext.Session.SetString("Token",result.Data.Token);HttpContext.Session.SetString("Name",result.Data.Name);HttpContext.Session.SetString("Role",result.Data.Role);
   var pending=HttpContext.Session.GetString("QrReturn");if(!string.IsNullOrEmpty(pending)){HttpContext.Session.Remove("QrReturn");return RedirectToAction(nameof(Qr),new{token=pending});}
   return RedirectToAction(nameof(Panel));
  }catch{return View(new TallerViewModel{Error="No se pudo conectar al servidor. Revisa la configuración e intenta nuevamente."});}
 }
 [HttpPost]public IActionResult Logout(){try{using var api=Api;if(SignedIn)api.Logout(Token);}catch{}HttpContext.Session.Clear();return Access();}
 private async Task<TallerViewModel> Load(string page){
  ViewData["Page"]=page;var model=new TallerViewModel{Name=HttpContext.Session.GetString("Name")??"Visitante",Role=Role};
  if(!SignedIn)return model;
  try{using var api=Api;var profile=api.Profile(Token);var accounts=api.Accounts(Token);
   if(profile.Code=="AUTH"||accounts.Code=="AUTH"){HttpContext.Session.Clear();model.Error="La sesión ha expirado.";return model;}
   model.Profile=profile.Data;model.Accounts=accounts.Data??[];if(!accounts.Ok)model.Error=accounts.Message;
   if(page=="Accounts"&&Staff)model.Customers=api.Customers(Token).Data??[];
   if(page=="History")model.Payments=(await api.PaymentsAsync(Token)).Data??[];
   if(page=="Merchants"&&Admin){model.Merchants=(await api.MerchantsAsync(Token)).Data??[];model.Qrs=(await api.QrRequestsAsync(Token)).Data??[];}
   if(page=="Customers"&&Admin)model.CustomerDetails=(await api.CustomerDetailsAsync(Token)).Data??[];
  }catch{model.Error="No se pudo consultar el servidor. Intenta nuevamente.";}
  return model;
 }
 private IActionResult Render(string view,TallerViewModel model)=>!SignedIn&&view!="Agencies"?Access():View(view,model);
 [HttpGet]public async Task<IActionResult> Panel(){if(!SignedIn)return Access();return Render("Panel",await Load("Panel"));}
 [HttpGet]public async Task<IActionResult> Transfer(){if(!SignedIn)return Access();return Render("Transfer",await Load("Transfer"));}
 [HttpGet]public async Task<IActionResult> Deposit(){if(!SignedIn)return Access();if(!Staff)return RedirectToAction(nameof(Panel));return Render("Cash",await Load("Deposit"));}
 [HttpGet]public async Task<IActionResult> Withdraw(){if(!SignedIn)return Access();if(!Staff)return RedirectToAction(nameof(Panel));return Render("Cash",await Load("Withdraw"));}
 [HttpGet]public async Task<IActionResult> Accounts(){if(!SignedIn)return Access();if(!Staff)return RedirectToAction(nameof(Panel));return Render("Accounts",await Load("Accounts"));}
 [HttpGet]public async Task<IActionResult> Reversals(){if(!SignedIn)return Access();if(!Staff)return RedirectToAction(nameof(Panel));return Render("Reversals",await Load("Reversals"));}
 [HttpGet]public async Task<IActionResult> Profile(){if(!SignedIn)return Access();return Render("Profile",await Load("Profile"));}
 [HttpGet]public async Task<IActionResult> Movements(string? accountNumber){
  if(!SignedIn)return Access();var model=await Load("Movements");model.AccountNumber=accountNumber??model.Accounts.FirstOrDefault()?.Number??"";
  if(model.AccountNumber!="")try{using var api=Api;var result=api.Movements(Token,model.AccountNumber);model.Movements=result.Data??[];if(!result.Ok)model.Error=result.Message;}catch{model.Error="No se pudieron consultar los movimientos.";}
  return Render("Movements",model);
 }
 [HttpPost]public async Task<IActionResult> Transfer(string SourceNumber,string DestinationNumber,string Amount){
  if(!SignedIn)return Access();var model=await Load("Transfer");
  if(!Money(Amount,out var amount))model.Error="Ingresa un importe positivo con un máximo de dos decimales.";
  else if(!model.OwnAccounts.Any(a=>a.Number==SourceNumber&&a.Status=="ACTIVA"))model.Error="Selecciona una cuenta de origen activa que te pertenezca.";
  else if(SourceNumber==DestinationNumber||!System.Text.RegularExpressions.Regex.IsMatch(DestinationNumber??"","^[0-9]{10}$"))model.Error="El destino debe tener diez dígitos y ser diferente del origen.";
  else try{using var api=Api;var result=api.Transfer(Token,SourceNumber,DestinationNumber!,amount);if(result.Ok){Flash(result.Message);return RedirectToAction(nameof(Transfer));}model.Error=result.Message;}catch{model.Error="No se pudo comprobar la transferencia. Revisa los movimientos antes de repetirla.";}
  return Render("Transfer",model);
 }
 [HttpPost]public async Task<IActionResult> Cash(string AccountNumber,string Amount,string Type){
  if(!SignedIn)return Access();if(!Staff)return RedirectToAction(nameof(Panel));var page=Type=="RETIRO"?"Withdraw":"Deposit";var model=await Load(page);
  if(Type is not("INGRESO"or"RETIRO")||!Money(Amount,out var amount))model.Error="Selecciona una operación e ingresa un importe positivo con dos decimales como máximo.";
  else if(!model.Accounts.Any(a=>a.Number==AccountNumber&&a.Status=="ACTIVA"))model.Error="Selecciona una cuenta activa de la lista.";
  else try{using var api=Api;var result=api.Movement(Token,AccountNumber,Type,amount);if(result.Ok){Flash(result.Message);return RedirectToAction(page);}model.Error=result.Message;}catch{model.Error="No se pudo comprobar el resultado. Consulta los movimientos antes de repetir.";}
  return Render("Cash",model);
 }
 [HttpPost]public async Task<IActionResult> Reverse(string movementId){
  if(!SignedIn)return Access();if(!Staff)return RedirectToAction(nameof(Panel));var model=await Load("Reversals");
  try{using var api=Api;var result=api.Reverse(Token,movementId);if(result.Ok){Flash(result.Message);return RedirectToAction(nameof(Reversals));}model.Error=result.Message;}catch{model.Error="No se pudo comprobar la reversa. Consulta el historial.";}return Render("Reversals",model);
 }
 [HttpPost]public async Task<IActionResult> CreateAccount(string customerId){
  if(!SignedIn)return Access();if(!Staff)return RedirectToAction(nameof(Panel));var model=await Load("Accounts");
  try{using var api=Api;var result=api.CreateAccount(Token,customerId);if(result.Ok){Flash($"Cuenta {result.Data!.Number} creada y asignada.");return RedirectToAction(nameof(Accounts));}model.Error=result.Message;}catch{model.Error="No se pudo crear la cuenta. Revisa la lista antes de repetir.";}return Render("Accounts",model);
 }
 [HttpGet]public async Task<IActionResult> Conversion(){if(!SignedIn)return Access();return Render("Conversion",await Load("Conversion"));}
 [HttpPost]public async Task<IActionResult> Conversion(string AccountNumber,string Currency){
  if(!SignedIn)return Access();var model=await Load("Conversion");var account=model.OwnAccounts.FirstOrDefault(a=>a.Number==AccountNumber);
  if(account==null)model.Error="Selecciona una de tus cuentas.";
  else try{using var api=Api;var result=await api.ConvertAsync(Token,account.Balance,"USD",Currency);model.Conversion=result.Data;if(!result.Ok)model.Error=result.Message;}catch{model.Error="La cotización no está disponible. Intenta nuevamente.";}
  return Render("Conversion",model);
 }
 [HttpGet]public async Task<IActionResult> Agencies(){ViewData["Page"]="Agencies";return View(await Load("Agencies"));}
 [HttpGet]public async Task<IActionResult> AgenciesData(){try{using var api=Api;var r=await api.AgenciesAsync();return r.Ok?Json(r.Data??[]):StatusCode(503,new{mensaje=r.Message});}catch{return StatusCode(503,new{mensaje="No se pudieron cargar las agencias. Intenta nuevamente."});}}
 [HttpGet]public async Task<IActionResult> Qr(string? token){
  if(!SignedIn){if(!string.IsNullOrWhiteSpace(token))HttpContext.Session.SetString("QrReturn",token);return Access();}
  var model=await Load("Qr");if(string.IsNullOrWhiteSpace(token))return Render("Qr",model);
  try{using var api=Api;var result=await api.ResolveQrAsync(Token,token);model.Qr=result.Data;
   if(!result.Ok){model.Error=result.Message;var saved=HttpContext.Session.GetString("QrPending");if(saved!=null){var prior=System.Text.Json.JsonSerializer.Deserialize<QrDto>(saved);if(prior?.QrToken==token)model.Qr=prior;}}
   if(model.Qr!=null){var keyName="QrKey:"+model.Qr.Id;var key=HttpContext.Session.GetString(keyName)??Guid.NewGuid().ToString();HttpContext.Session.SetString(keyName,key);model.IdempotencyKey=key;HttpContext.Session.SetString("QrPending",System.Text.Json.JsonSerializer.Serialize(model.Qr));}
  }catch{model.Error="No se pudo validar el QR. Vuelve a intentarlo.";}return Render("Qr",model);
 }
 [HttpPost]public async Task<IActionResult> PayQr(string QrToken,string SourceNumber,string IdempotencyKey){
  if(!SignedIn)return Access();var model=await Load("Qr");var saved=HttpContext.Session.GetString("QrPending");if(saved!=null)model.Qr=System.Text.Json.JsonSerializer.Deserialize<QrDto>(saved);model.IdempotencyKey=IdempotencyKey;
  if(model.Qr==null||model.Qr.QrToken!=QrToken||HttpContext.Session.GetString("QrKey:"+model.Qr.Id)!=IdempotencyKey)model.Error="La confirmación no coincide con el QR. Valídalo de nuevo.";
  else try{using var api=Api;var result=await api.PayQrAsync(new(){Token=Token,QrToken=QrToken,SourceNumber=SourceNumber,IdempotencyKey=IdempotencyKey});if(result.Ok&&result.Data!=null){Flash(result.Message);return RedirectToAction(nameof(Payment),new{id=result.Data.Id});}model.Error=result.Message;}catch{model.Error="No se pudo comprobar la respuesta. Puedes verificar el historial o reintentar esta misma operación con su clave, sin iniciar otro pago.";}
  return Render("Qr",model);
 }
 [HttpGet]public async Task<IActionResult> History(){if(!SignedIn)return Access();return Render("History",await Load("History"));}
 [HttpGet]public async Task<IActionResult> Payment(string id){
  if(!SignedIn)return Access();var model=await Load("Payment");try{using var api=Api;var r=await api.PaymentAsync(Token,id);model.Payment=r.Data;if(!r.Ok)model.Error=r.Message;}catch{model.Error="No se pudo consultar el comprobante.";}return Render("Payment",model);
 }
 [HttpPost]public async Task<IActionResult> ReversePayment(string id){if(!SignedIn)return Access();if(!Admin)return RedirectToAction(nameof(Panel));try{using var api=Api;var r=await api.ReversePaymentAsync(Token,id);Flash(r.Message,r.Ok);}catch{Flash("No se pudo comprobar la anulación. Actualiza el historial.",false);}return RedirectToAction(nameof(Payment),new{id});}
 [HttpGet]public async Task<IActionResult> Merchants(string? qr){if(!SignedIn)return Access();if(!Admin)return RedirectToAction(nameof(Panel));var model=await Load("Merchants");model.GeneratedQr=model.Qrs.FirstOrDefault(q=>q.QrToken==qr);return Render("Merchants",model);}
 [HttpPost]public async Task<IActionResult> RegisterMerchant(MerchantRequest Merchant){
  if(!SignedIn)return Access();if(!Admin)return RedirectToAction(nameof(Panel));Normalize(Merchant);Merchant.Token=Token;var model=await Load("Merchants");model.Merchant=Merchant;
  try{using var api=Api;var result=await api.CreateMerchantAsync(Merchant);if(result.Ok){Flash(result.Message);return RedirectToAction(nameof(Merchants));}model.Error=result.Message;}catch{model.Error="No se pudo registrar el comercio.";}return Render("Merchants",model);
 }
 [HttpPost]public async Task<IActionResult> CreateQr(string MerchantId,string Amount,int Minutes){
  if(!SignedIn)return Access();if(!Admin)return RedirectToAction(nameof(Panel));var model=await Load("Merchants");
  if(!Money(Amount,out var value))model.Error="Ingresa un importe positivo con hasta dos decimales.";
  else try{using var api=Api;var result=await api.CreateQrAsync(new(){Token=Token,MerchantId=MerchantId,Amount=value,Minutes=Minutes});if(result.Ok&&result.Data!=null){Flash(result.Message);return RedirectToAction(nameof(Merchants),new{qr=result.Data.QrToken});}model.Error=result.Message;}catch{model.Error="No se pudo generar la solicitud QR.";}
  return Render("Merchants",model);
 }
 [HttpPost]public async Task<IActionResult> RevokeQr(string qrToken){if(!SignedIn)return Access();if(!Admin)return RedirectToAction(nameof(Panel));try{using var api=Api;var r=await api.RevokeQrAsync(Token,qrToken);Flash(r.Message,r.Ok);}catch{Flash("No se pudo revocar la solicitud.",false);}return RedirectToAction(nameof(Merchants));}
 [HttpGet]public async Task<IActionResult> Customers(string? id){if(!SignedIn)return Access();if(!Admin)return RedirectToAction(nameof(Panel));var m=await Load("Customers");var c=m.CustomerDetails.FirstOrDefault(c=>c.Id==id);if(c!=null)m.Customer=new(){Id=c.Id,UserName=c.UserName,FirstName=c.FirstName,LastName=c.LastName,Phone=c.Phone,Email=c.Email,Identification=c.Identification};return Render("Customers",m);}
 [HttpPost]public async Task<IActionResult> SaveCustomer(CustomerWriteRequest Customer){
  if(!SignedIn)return Access();if(!Admin)return RedirectToAction(nameof(Panel));Normalize(Customer);Customer.Token=Token;var m=await Load("Customers");m.Customer=Customer;
  try{using var api=Api;var result=string.IsNullOrWhiteSpace(Customer.Id)?await api.RegisterCustomerAsync(Customer):await api.UpdateCustomerAsync(Customer);if(result.Ok){Flash(result.Message);return RedirectToAction(nameof(Customers));}m.Error=result.Message;}catch{m.Error="No se pudieron guardar los datos del cliente.";}return Render("Customers",m);
 }
 public IActionResult Failure()=>View("Login",new TallerViewModel{Error="No se pudo completar la solicitud. Vuelve a ingresar."});
 private static void Normalize(object model){foreach(var p in model.GetType().GetProperties())if(p.PropertyType==typeof(string)&&p.CanWrite&&p.GetValue(model)==null)p.SetValue(model,"");}
 private void Flash(string message,bool success=true){TempData["Message"]=message;TempData["MessageOk"]=success?"true":"false";}
 private static bool Money(string? value,out decimal amount)=>decimal.TryParse((value??"").Replace(',','.'),NumberStyles.AllowDecimalPoint,CultureInfo.InvariantCulture,out amount)&&amount>0&&amount<=9999999999999.99m&&decimal.Round(amount,2)==amount;
}
