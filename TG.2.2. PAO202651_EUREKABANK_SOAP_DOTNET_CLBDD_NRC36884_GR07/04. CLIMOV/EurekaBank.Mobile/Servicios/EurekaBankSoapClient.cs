using System.ServiceModel;
using EurekaBank.Contracts;

namespace EurekaBank.Client;

public sealed class EurekaBankSoapClient(string? endpoint = null) : IDisposable
{
    private readonly ChannelFactory<IEurekaBankSoapClient> factory = new(new BasicHttpBinding(ResolveEndpoint(endpoint).StartsWith("https://",StringComparison.OrdinalIgnoreCase)?BasicHttpSecurityMode.Transport:BasicHttpSecurityMode.None) { MaxReceivedMessageSize = 2 * 1024 * 1024 }, new EndpointAddress(ResolveEndpoint(endpoint)));
    private T Call<T>(Func<IEurekaBankSoapClient,T> action) {
     var channel=factory.CreateChannel();try{var result=action(channel);((IClientChannel)channel).Close();return result;}catch{((IClientChannel)channel).Abort();throw;}
    }
    private async Task<T> CallAsync<T>(Func<IEurekaBankSoapClient,Task<T>> action) {
     var channel=factory.CreateChannel();try{var result=await action(channel);((IClientChannel)channel).Close();return result;}catch{((IClientChannel)channel).Abort();throw;}
    }
    public ServiceResult<LoginDto> Login(string user, string password) => Call(channel => channel.Login(new LoginRequest { UserName = user, Password = password }));
    public ServiceResult<bool> Logout(string token) => Call(channel => channel.Logout(new TokenRequest { Token = token }));
    public ServiceResult<List<AccountDto>> Accounts(string token) => Call(channel => channel.GetAccounts(new TokenRequest { Token = token }));
    public ServiceResult<ProfileDto> Profile(string token) => Call(channel => channel.GetProfile(new TokenRequest { Token = token }));
    public ServiceResult<List<CustomerDto>> Customers(string token) => Call(channel => channel.GetCustomers(new TokenRequest { Token = token }));
    public ServiceResult<List<MovementDto>> Movements(string token, string number) => Call(channel => channel.GetMovements(new QueryRequest { Token = token, AccountNumber = number }));
    public ServiceResult<MovementDto> Movement(string token, string number, string type, decimal amount) => Call(channel => channel.RegisterMovement(new MoneyRequest { Token = token, AccountNumber = number, Type = type, Amount = amount }));
    public ServiceResult<List<MovementDto>> Transfer(string token, string origin, string destination, decimal amount) => Call(channel => channel.Transfer(new TransferRequest { Token = token, SourceNumber = origin, DestinationNumber = destination, Amount = amount }));
    public ServiceResult<MovementDto> Reverse(string token, string id) => Call(channel => channel.Reverse(new ReverseRequest { Token = token, MovementId = id }));
    public ServiceResult<AccountDto> CreateAccount(string token, string customerId) => Call(channel => channel.CreateAccount(new CreateAccountRequest { Token = token, CustomerId = customerId }));
    public void Dispose() { try { factory.Close(); } catch { factory.Abort(); } }

    public Task<ServiceResult<List<AgencyDto>>> AgenciesAsync()=>Task.FromResult(Call(channel=>channel.GetAgencies()));
    public ServiceResult<List<AgencyDto>> Agencies()=>AgenciesAsync().GetAwaiter().GetResult();

    public Task<ServiceResult<ConversionDto>> ConvertAsync(string token, decimal amount, string from, string to)=>CallAsync(channel=>channel.Convert(new ConversionRequest{Token=token,Amount=amount,From=from,To=to}));
    public ServiceResult<ConversionDto> Convert(string token, decimal amount, string from, string to)=>ConvertAsync(token,amount,from,to).GetAwaiter().GetResult();

    public Task<ServiceResult<List<MerchantDto>>> MerchantsAsync(string token)=>Task.FromResult(Call(channel=>channel.GetMerchants(new TokenRequest{Token=token})));
    public ServiceResult<List<MerchantDto>> Merchants(string token)=>MerchantsAsync(token).GetAwaiter().GetResult();

    public Task<ServiceResult<MerchantDto>> CreateMerchantAsync(MerchantRequest request)=>CallAsync(channel=>channel.CreateMerchant(request));
    public ServiceResult<MerchantDto> CreateMerchant(MerchantRequest request)=>CreateMerchantAsync(request).GetAwaiter().GetResult();

    public Task<ServiceResult<QrDto>> CreateQrAsync(CreateQrRequest request)=>CallAsync(channel=>channel.CreateQr(request));
    public ServiceResult<QrDto> CreateQr(CreateQrRequest request)=>CreateQrAsync(request).GetAwaiter().GetResult();

    public Task<ServiceResult<List<QrDto>>> QrRequestsAsync(string token)=>Task.FromResult(Call(channel=>channel.ListQrRequests(new TokenRequest{Token=token})));
    public ServiceResult<List<QrDto>> QrRequests(string token)=>QrRequestsAsync(token).GetAwaiter().GetResult();

    public Task<ServiceResult<QrDto>> ResolveQrAsync(string token,string qrToken)=>Task.FromResult(Call(channel=>channel.ResolveQr(new QrQuery{Token=token,QrToken=qrToken})));
    public ServiceResult<QrDto> ResolveQr(string token,string qrToken)=>ResolveQrAsync(token,qrToken).GetAwaiter().GetResult();

    public Task<ServiceResult<QrDto>> RevokeQrAsync(string token,string qrToken)=>CallAsync(channel=>channel.RevokeQr(new QrQuery{Token=token,QrToken=qrToken}));
    public ServiceResult<QrDto> RevokeQr(string token,string qrToken)=>RevokeQrAsync(token,qrToken).GetAwaiter().GetResult();

    public Task<ServiceResult<PaymentDto>> PayQrAsync(PayQrRequest request)=>CallAsync(channel=>channel.PayQr(request));
    public ServiceResult<PaymentDto> PayQr(PayQrRequest request)=>PayQrAsync(request).GetAwaiter().GetResult();

    public Task<ServiceResult<List<PaymentDto>>> PaymentsAsync(string token)=>Task.FromResult(Call(channel=>channel.GetPayments(new TokenRequest{Token=token})));
    public ServiceResult<List<PaymentDto>> Payments(string token)=>PaymentsAsync(token).GetAwaiter().GetResult();

    public Task<ServiceResult<PaymentDto>> PaymentAsync(string token,string paymentId)=>Task.FromResult(Call(channel=>channel.GetPayment(new PaymentQuery{Token=token,PaymentId=paymentId})));
    public ServiceResult<PaymentDto> Payment(string token,string paymentId)=>PaymentAsync(token,paymentId).GetAwaiter().GetResult();

    public Task<ServiceResult<PaymentDto>> ReversePaymentAsync(string token,string paymentId)=>CallAsync(channel=>channel.ReversePayment(new PaymentQuery{Token=token,PaymentId=paymentId}));
    public ServiceResult<PaymentDto> ReversePayment(string token,string paymentId)=>ReversePaymentAsync(token,paymentId).GetAwaiter().GetResult();

    public Task<ServiceResult<List<CustomerDetailsDto>>> CustomerDetailsAsync(string token)=>Task.FromResult(Call(channel=>channel.GetCustomerDetails(new TokenRequest{Token=token})));
    public ServiceResult<List<CustomerDetailsDto>> CustomerDetails(string token)=>CustomerDetailsAsync(token).GetAwaiter().GetResult();

    public Task<ServiceResult<CustomerDetailsDto>> RegisterCustomerAsync(CustomerWriteRequest request)=>CallAsync(channel=>channel.RegisterCustomer(request));
    public ServiceResult<CustomerDetailsDto> RegisterCustomer(CustomerWriteRequest request)=>RegisterCustomerAsync(request).GetAwaiter().GetResult();

    public Task<ServiceResult<CustomerDetailsDto>> UpdateCustomerAsync(CustomerWriteRequest request)=>CallAsync(channel=>channel.UpdateCustomer(request));
    public ServiceResult<CustomerDetailsDto> UpdateCustomer(CustomerWriteRequest request)=>UpdateCustomerAsync(request).GetAwaiter().GetResult();

    private static string ResolveEndpoint(string? endpoint) {
     EurekaBank.Configuration.EnvironmentFile.Load();
#if ANDROID
     return endpoint ?? EurekaBank.Mobile.Servicios.ConfiguracionServidor.Url;
#else
     return endpoint ?? Environment.GetEnvironmentVariable("EUREKABANK_URL") ?? "http://localhost:51241/EurekaBankSoap.svc";
#endif
    }
}
