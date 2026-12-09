using EurekaBank.Contracts;
namespace EurekaBank.Mobile.Controladores;
public sealed partial class BancaControlador {
 public bool EsAdministrador=>Sesion?.Role=="ADMIN";
 public Task<ServiceResult<ProfileDto>> MashupProfile()=>Task.Run(()=>Soap.Profile(Sesion!.Token));
 public Task<ServiceResult<List<AccountDto>>> MashupAccounts()=>Task.Run(()=>Soap.Accounts(Sesion!.Token));
 public Task<ServiceResult<ConversionDto>> MashupConvert(decimal amount,string currency)=>Soap.ConvertAsync(Sesion!.Token,amount,"USD",currency);
 public Task<ServiceResult<List<AgencyDto>>> MashupAgencies()=>Soap.AgenciesAsync();
 public Task<ServiceResult<QrDto>> MashupResolve(string token)=>Soap.ResolveQrAsync(Sesion!.Token,token);
 public Task<ServiceResult<PaymentDto>> MashupPay(string qr,string source,string key)=>Soap.PayQrAsync(new(){Token=Sesion!.Token,QrToken=qr,SourceNumber=source,IdempotencyKey=key});
 public Task<ServiceResult<List<PaymentDto>>> MashupPayments()=>Soap.PaymentsAsync(Sesion!.Token);
 public Task<ServiceResult<PaymentDto>> MashupPayment(string id)=>Soap.PaymentAsync(Sesion!.Token,id);
 public Task<ServiceResult<PaymentDto>> MashupReversePayment(string id)=>Soap.ReversePaymentAsync(Sesion!.Token,id);
 public Task<ServiceResult<List<MerchantDto>>> MashupMerchants()=>Soap.MerchantsAsync(Sesion!.Token);
 public Task<ServiceResult<MerchantDto>> MashupCreateMerchant(MerchantRequest request){request.Token=Sesion!.Token;return Soap.CreateMerchantAsync(request);}
 public Task<ServiceResult<QrDto>> MashupCreateQr(string id,decimal amount,int minutes)=>Soap.CreateQrAsync(new(){Token=Sesion!.Token,MerchantId=id,Amount=amount,Minutes=minutes});
 public Task<ServiceResult<List<QrDto>>> MashupRequests()=>Soap.QrRequestsAsync(Sesion!.Token);
 public Task<ServiceResult<QrDto>> MashupRevoke(string token)=>Soap.RevokeQrAsync(Sesion!.Token,token);
 public Task<ServiceResult<List<CustomerDetailsDto>>> MashupCustomers()=>Soap.CustomerDetailsAsync(Sesion!.Token);
 public Task<ServiceResult<CustomerDetailsDto>> MashupRegisterCustomer(CustomerWriteRequest request){request.Token=Sesion!.Token;return Soap.RegisterCustomerAsync(request);}
 public Task<ServiceResult<CustomerDetailsDto>> MashupUpdateCustomer(CustomerWriteRequest request){request.Token=Sesion!.Token;return Soap.UpdateCustomerAsync(request);}
}
