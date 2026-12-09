using EurekaBank.Contracts;
namespace EurekaBank.Mobile.Controladores;
public sealed partial class BancaControlador {
 public bool EsAdministrador=>Sesion?.Role=="ADMIN";
 public Task<ServiceResult<ProfileDto>> MashupProfile()=>Task.Run(()=>Api.Profile(Sesion!.Token));
 public Task<ServiceResult<List<AccountDto>>> MashupAccounts()=>Task.Run(()=>Api.Accounts(Sesion!.Token));
 public Task<ServiceResult<ConversionDto>> MashupConvert(decimal amount,string currency)=>Api.ConvertAsync(Sesion!.Token,amount,"USD",currency);
 public Task<ServiceResult<List<AgencyDto>>> MashupAgencies()=>Api.AgenciesAsync();
 public Task<ServiceResult<QrDto>> MashupResolve(string token)=>Api.ResolveQrAsync(Sesion!.Token,token);
 public Task<ServiceResult<PaymentDto>> MashupPay(string qr,string source,string key)=>Api.PayQrAsync(new(){Token=Sesion!.Token,QrToken=qr,SourceNumber=source,IdempotencyKey=key});
 public Task<ServiceResult<List<PaymentDto>>> MashupPayments()=>Api.PaymentsAsync(Sesion!.Token);
 public Task<ServiceResult<PaymentDto>> MashupPayment(string id)=>Api.PaymentAsync(Sesion!.Token,id);
 public Task<ServiceResult<PaymentDto>> MashupReversePayment(string id)=>Api.ReversePaymentAsync(Sesion!.Token,id);
 public Task<ServiceResult<List<MerchantDto>>> MashupMerchants()=>Api.MerchantsAsync(Sesion!.Token);
 public Task<ServiceResult<MerchantDto>> MashupCreateMerchant(MerchantRequest request){request.Token=Sesion!.Token;return Api.CreateMerchantAsync(request);}
 public Task<ServiceResult<QrDto>> MashupCreateQr(string id,decimal amount,int minutes)=>Api.CreateQrAsync(new(){Token=Sesion!.Token,MerchantId=id,Amount=amount,Minutes=minutes});
 public Task<ServiceResult<List<QrDto>>> MashupRequests()=>Api.QrRequestsAsync(Sesion!.Token);
 public Task<ServiceResult<QrDto>> MashupRevoke(string token)=>Api.RevokeQrAsync(Sesion!.Token,token);
 public Task<ServiceResult<List<CustomerDetailsDto>>> MashupCustomers()=>Api.CustomerDetailsAsync(Sesion!.Token);
 public Task<ServiceResult<CustomerDetailsDto>> MashupRegisterCustomer(CustomerWriteRequest request){request.Token=Sesion!.Token;return Api.RegisterCustomerAsync(request);}
 public Task<ServiceResult<CustomerDetailsDto>> MashupUpdateCustomer(CustomerWriteRequest request){request.Token=Sesion!.Token;return Api.UpdateCustomerAsync(request);}
}
