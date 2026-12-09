using EurekaBank.Contracts;
namespace EurekaBank.Server;
public sealed class EurekaBankSoapService(EurekaBankService bank,MashupService mashup):IEurekaBankSoapService {
 public ServiceResult<LoginDto> Login(LoginRequest request)=>bank.Login(request);
 public ServiceResult<bool> Logout(TokenRequest request)=>bank.Logout(request);
 public ServiceResult<List<AccountDto>> GetAccounts(TokenRequest request)=>bank.GetAccounts(request);
 public ServiceResult<ProfileDto> GetProfile(TokenRequest request)=>bank.GetProfile(request);
 public ServiceResult<List<CustomerDto>> GetCustomers(TokenRequest request)=>bank.GetCustomers(request);
 public ServiceResult<List<MovementDto>> GetMovements(QueryRequest request)=>bank.GetMovements(request);
 public ServiceResult<MovementDto> RegisterMovement(MoneyRequest request)=>bank.RegisterMovement(request);
 public ServiceResult<List<MovementDto>> Transfer(TransferRequest request)=>bank.Transfer(request);
 public ServiceResult<MovementDto> Reverse(ReverseRequest request)=>bank.Reverse(request);
 public ServiceResult<AccountDto> CreateAccount(CreateAccountRequest request)=>bank.CreateAccount(request);
 public ServiceResult<List<AgencyDto>> GetAgencies()=>mashup.GetAgencies();
 public Task<ServiceResult<ConversionDto>> Convert(ConversionRequest request)=>mashup.Convert(request);
 public ServiceResult<List<MerchantDto>> GetMerchants(TokenRequest request)=>mashup.GetMerchants(request);
 public Task<ServiceResult<MerchantDto>> CreateMerchant(MerchantRequest request)=>mashup.CreateMerchant(request);
 public Task<ServiceResult<QrDto>> CreateQr(CreateQrRequest request)=>mashup.CreateQr(request);
 public ServiceResult<List<QrDto>> ListQrRequests(TokenRequest request)=>mashup.ListQrRequests(request);
 public ServiceResult<QrDto> ResolveQr(QrQuery request)=>mashup.ResolveQr(request);
 public Task<ServiceResult<QrDto>> RevokeQr(QrQuery request)=>mashup.RevokeQr(request);
 public Task<ServiceResult<PaymentDto>> PayQr(PayQrRequest request)=>mashup.PayQr(request);
 public ServiceResult<List<PaymentDto>> GetPayments(TokenRequest request)=>mashup.GetPayments(request);
 public ServiceResult<PaymentDto> GetPayment(PaymentQuery request)=>mashup.GetPayment(request);
 public Task<ServiceResult<PaymentDto>> ReversePayment(PaymentQuery request)=>mashup.ReversePayment(request);
 public ServiceResult<List<CustomerDetailsDto>> GetCustomerDetails(TokenRequest request)=>mashup.GetCustomerDetails(request);
 public Task<ServiceResult<CustomerDetailsDto>> RegisterCustomer(CustomerWriteRequest request)=>mashup.RegisterCustomer(request);
 public Task<ServiceResult<CustomerDetailsDto>> UpdateCustomer(CustomerWriteRequest request)=>mashup.UpdateCustomer(request);
}
