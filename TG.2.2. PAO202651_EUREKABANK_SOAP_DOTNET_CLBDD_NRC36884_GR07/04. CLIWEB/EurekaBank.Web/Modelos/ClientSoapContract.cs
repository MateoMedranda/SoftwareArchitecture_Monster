using System.ServiceModel;

namespace EurekaBank.Contracts;

// Contrato consumido por los cuatro clientes .NET. Las acciones y tipos se mantienen estables.
[ServiceContract(Name = "EurekaBankSoap", Namespace = "https://eurekabank.edu.ec/soap")]
public interface IEurekaBankSoapClient
{
    [OperationContract] ServiceResult<LoginDto> Login(LoginRequest request);
    [OperationContract] ServiceResult<bool> Logout(TokenRequest request);
    [OperationContract] ServiceResult<List<AccountDto>> GetAccounts(TokenRequest request);
    [OperationContract] ServiceResult<ProfileDto> GetProfile(TokenRequest request);
    [OperationContract] ServiceResult<List<CustomerDto>> GetCustomers(TokenRequest request);
    [OperationContract] ServiceResult<List<MovementDto>> GetMovements(QueryRequest request);
    [OperationContract] ServiceResult<MovementDto> RegisterMovement(MoneyRequest request);
    [OperationContract] ServiceResult<List<MovementDto>> Transfer(TransferRequest request);
    [OperationContract] ServiceResult<MovementDto> Reverse(ReverseRequest request);
    [OperationContract] ServiceResult<AccountDto> CreateAccount(CreateAccountRequest request);

    [OperationContract] ServiceResult<List<AgencyDto>> GetAgencies();

    [OperationContract] Task<ServiceResult<ConversionDto>> Convert(ConversionRequest request);

    [OperationContract] ServiceResult<List<MerchantDto>> GetMerchants(TokenRequest request);

    [OperationContract] Task<ServiceResult<MerchantDto>> CreateMerchant(MerchantRequest request);

    [OperationContract] Task<ServiceResult<QrDto>> CreateQr(CreateQrRequest request);

    [OperationContract] ServiceResult<List<QrDto>> ListQrRequests(TokenRequest request);

    [OperationContract] ServiceResult<QrDto> ResolveQr(QrQuery request);

    [OperationContract] Task<ServiceResult<QrDto>> RevokeQr(QrQuery request);

    [OperationContract] Task<ServiceResult<PaymentDto>> PayQr(PayQrRequest request);

    [OperationContract] ServiceResult<List<PaymentDto>> GetPayments(TokenRequest request);

    [OperationContract] ServiceResult<PaymentDto> GetPayment(PaymentQuery request);

    [OperationContract] Task<ServiceResult<PaymentDto>> ReversePayment(PaymentQuery request);

    [OperationContract] ServiceResult<List<CustomerDetailsDto>> GetCustomerDetails(TokenRequest request);

    [OperationContract] Task<ServiceResult<CustomerDetailsDto>> RegisterCustomer(CustomerWriteRequest request);

    [OperationContract] Task<ServiceResult<CustomerDetailsDto>> UpdateCustomer(CustomerWriteRequest request);
}
