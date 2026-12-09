using System.Net.Http;
using System.Net.Http.Headers;
using System.Net.Http.Json;
using System.Text.Json;
using EurekaBank.Contracts;

namespace EurekaBank.Client;

/// <summary>Cliente HTTP que encapsula el consumo de la API REST v1.</summary>
public sealed class EurekaBankRestClient(HttpClient http) : IDisposable
{
    public EurekaBankRestClient():this(DefaultHttpClient()) {}
    private static HttpClient DefaultHttpClient(){
     EurekaBank.Configuration.EnvironmentFile.Load();
#if ANDROID
     var url=EurekaBank.Mobile.Servicios.ConfiguracionServidor.Url;
#else
     var url=Environment.GetEnvironmentVariable("EUREKABANK_REST_URL")??"http://localhost:62558/api/v1";
#endif
     return new HttpClient{BaseAddress=new Uri(url.TrimEnd('/')+"/"),Timeout=TimeSpan.FromSeconds(30)};
    }

    private static readonly JsonSerializerOptions JsonOptions = new(JsonSerializerDefaults.Web)
    {
        PropertyNameCaseInsensitive = true
    };

    public ServiceResult<LoginDto> Login(string user, string password)
    {
        return Send<LoginDto>(Post("auth/sessions", new LoginRequest
        {
            UserName = user,
            Password = password
        }));
    }

    public ServiceResult<bool> Logout(string token) => Send<bool>(Delete("auth/sessions/current", token));
    public ServiceResult<List<AccountDto>> Accounts(string token) => Send<List<AccountDto>>(Get("accounts", token));
    public ServiceResult<ProfileDto> Profile(string token) => Send<ProfileDto>(Get("profile", token));
    public ServiceResult<List<CustomerDto>> Customers(string token) => Send<List<CustomerDto>>(Get("customers", token));
    public ServiceResult<List<MovementDto>> Movements(string token, string number) => Send<List<MovementDto>>(Get($"accounts/{Uri.EscapeDataString(number)}/movements", token));
    public ServiceResult<MovementDto> Movement(string token, string number, string type, decimal amount) => Send<MovementDto>(Post($"accounts/{Uri.EscapeDataString(number)}/movements", new { type, amount }, token));
    public ServiceResult<List<MovementDto>> Transfer(string token, string origin, string destination, decimal amount) => Send<List<MovementDto>>(Post("transfers", new { sourceNumber = origin, destinationNumber = destination, amount }, token));
    public ServiceResult<MovementDto> Reverse(string token, string id) => Send<MovementDto>(Post($"movements/{Uri.EscapeDataString(id)}/reversals", null, token));
    public ServiceResult<AccountDto> CreateAccount(string token, string customerId) => Send<AccountDto>(Post("accounts", new { customerId }, token));

    private ServiceResult<T> Send<T>(HttpRequestMessage request)
    {
        using (request)
        using (var response = http.SendAsync(request).GetAwaiter().GetResult())
        {
            var body = response.Content.ReadAsStringAsync().GetAwaiter().GetResult();
            return JsonSerializer.Deserialize<ServiceResult<T>>(body, JsonOptions)
                ?? ServiceResult<T>.Fail("HTTP", $"El servidor respondió con {(int)response.StatusCode}.");
        }
    }

    private static HttpRequestMessage Get(string path, string token) => Request(HttpMethod.Get, path, token);
    private static HttpRequestMessage Delete(string path, string token) => Request(HttpMethod.Delete, path, token);

    private static HttpRequestMessage Post(string path, object? body, string? token = null)
    {
        var request = Request(HttpMethod.Post, path, token);
        if (body is not null)
        {
            request.Content = JsonContent.Create(body, options: JsonOptions);
        }

        return request;
    }

    private static HttpRequestMessage Request(HttpMethod method, string path, string? token = null)
    {
        var request = new HttpRequestMessage(method, path);
        if (!string.IsNullOrWhiteSpace(token))
        {
            request.Headers.Authorization = new AuthenticationHeaderValue("Bearer", token);
        }

        return request;
    }


    public void Dispose()=>http.Dispose();
    private static HttpRequestMessage Put(string path,object body,string token) {var request=Request(HttpMethod.Put,path,token);request.Content=JsonContent.Create(body,options:JsonOptions);return request;}
    private async Task<ServiceResult<T>> SendAsync<T>(HttpRequestMessage request) {
     using(request)using(var response=await http.SendAsync(request)){
      var body=await response.Content.ReadAsStringAsync();
      try{return JsonSerializer.Deserialize<ServiceResult<T>>(body,JsonOptions)??ServiceResult<T>.Fail("HTTP","El servidor devolvió una respuesta vacía.");}
      catch(JsonException){return ServiceResult<T>.Fail("HTTP","El servidor no está disponible. Revisa la dirección configurada.");}
     }
    }

    public Task<ServiceResult<List<AgencyDto>>> AgenciesAsync()=>SendAsync<List<AgencyDto>>(Get("agencies", ""));
    public ServiceResult<List<AgencyDto>> Agencies()=>AgenciesAsync().GetAwaiter().GetResult();

    public Task<ServiceResult<ConversionDto>> ConvertAsync(string token, decimal amount, string from, string to)=>SendAsync<ConversionDto>(Post("conversion",new { amount,from,to },token));
    public ServiceResult<ConversionDto> Convert(string token, decimal amount, string from, string to)=>ConvertAsync(token,amount,from,to).GetAwaiter().GetResult();

    public Task<ServiceResult<List<MerchantDto>>> MerchantsAsync(string token)=>SendAsync<List<MerchantDto>>(Get("merchants",token));
    public ServiceResult<List<MerchantDto>> Merchants(string token)=>MerchantsAsync(token).GetAwaiter().GetResult();

    public Task<ServiceResult<MerchantDto>> CreateMerchantAsync(MerchantRequest request)=>SendAsync<MerchantDto>(Post("merchants",request,request.Token));
    public ServiceResult<MerchantDto> CreateMerchant(MerchantRequest request)=>CreateMerchantAsync(request).GetAwaiter().GetResult();

    public Task<ServiceResult<QrDto>> CreateQrAsync(CreateQrRequest request)=>SendAsync<QrDto>(Post("qr/requests",request,request.Token));
    public ServiceResult<QrDto> CreateQr(CreateQrRequest request)=>CreateQrAsync(request).GetAwaiter().GetResult();

    public Task<ServiceResult<List<QrDto>>> QrRequestsAsync(string token)=>SendAsync<List<QrDto>>(Get("qr/requests",token));
    public ServiceResult<List<QrDto>> QrRequests(string token)=>QrRequestsAsync(token).GetAwaiter().GetResult();

    public Task<ServiceResult<QrDto>> ResolveQrAsync(string token,string qrToken)=>SendAsync<QrDto>(Post("qr/resolve",new { qrToken },token));
    public ServiceResult<QrDto> ResolveQr(string token,string qrToken)=>ResolveQrAsync(token,qrToken).GetAwaiter().GetResult();

    public Task<ServiceResult<QrDto>> RevokeQrAsync(string token,string qrToken)=>SendAsync<QrDto>(Post("qr/requests/revoke",new { qrToken },token));
    public ServiceResult<QrDto> RevokeQr(string token,string qrToken)=>RevokeQrAsync(token,qrToken).GetAwaiter().GetResult();

    public Task<ServiceResult<PaymentDto>> PayQrAsync(PayQrRequest request)=>SendAsync<PaymentDto>(Post("qr/payments",request,request.Token));
    public ServiceResult<PaymentDto> PayQr(PayQrRequest request)=>PayQrAsync(request).GetAwaiter().GetResult();

    public Task<ServiceResult<List<PaymentDto>>> PaymentsAsync(string token)=>SendAsync<List<PaymentDto>>(Get("qr/payments",token));
    public ServiceResult<List<PaymentDto>> Payments(string token)=>PaymentsAsync(token).GetAwaiter().GetResult();

    public Task<ServiceResult<PaymentDto>> PaymentAsync(string token,string paymentId)=>SendAsync<PaymentDto>(Get($"qr/payments/{Uri.EscapeDataString(paymentId)}",token));
    public ServiceResult<PaymentDto> Payment(string token,string paymentId)=>PaymentAsync(token,paymentId).GetAwaiter().GetResult();

    public Task<ServiceResult<PaymentDto>> ReversePaymentAsync(string token,string paymentId)=>SendAsync<PaymentDto>(Post($"qr/payments/{Uri.EscapeDataString(paymentId)}/reversal",null,token));
    public ServiceResult<PaymentDto> ReversePayment(string token,string paymentId)=>ReversePaymentAsync(token,paymentId).GetAwaiter().GetResult();

    public Task<ServiceResult<List<CustomerDetailsDto>>> CustomerDetailsAsync(string token)=>SendAsync<List<CustomerDetailsDto>>(Get("customer-details",token));
    public ServiceResult<List<CustomerDetailsDto>> CustomerDetails(string token)=>CustomerDetailsAsync(token).GetAwaiter().GetResult();

    public Task<ServiceResult<CustomerDetailsDto>> RegisterCustomerAsync(CustomerWriteRequest request)=>SendAsync<CustomerDetailsDto>(Post("customer-details",request,request.Token));
    public ServiceResult<CustomerDetailsDto> RegisterCustomer(CustomerWriteRequest request)=>RegisterCustomerAsync(request).GetAwaiter().GetResult();

    public Task<ServiceResult<CustomerDetailsDto>> UpdateCustomerAsync(CustomerWriteRequest request)=>SendAsync<CustomerDetailsDto>(Put("customer-details",request,request.Token));
    public ServiceResult<CustomerDetailsDto> UpdateCustomer(CustomerWriteRequest request)=>UpdateCustomerAsync(request).GetAwaiter().GetResult();
}
