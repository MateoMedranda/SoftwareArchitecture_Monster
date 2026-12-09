using EurekaBank.Contracts;
using Microsoft.AspNetCore.Mvc;
namespace EurekaBank.Server.Controladores;
[ApiController,Route("api/v1")]
public sealed class MashupApiController(MashupService service):ControllerBase {
 private string Token=>Request.Headers.Authorization.ToString().StartsWith("Bearer ",StringComparison.OrdinalIgnoreCase)?Request.Headers.Authorization.ToString()[7..].Trim():"";
 private ActionResult<ServiceResult<T>> Respond<T>(ServiceResult<T> r)=>r.Code switch {"AUTH"=>Unauthorized(r),"FORBIDDEN"=>StatusCode(403,r),"NOT_FOUND"=>NotFound(r),"CONFLICT"=>Conflict(r),"EXPIRED"=>StatusCode(410,r),"PROVIDER"=>StatusCode(502,r),"VALIDATION"or"FUNDS"or"ACCOUNT"=>BadRequest(r),_=>Ok(r)};
 [HttpGet("agencies")]public ActionResult<ServiceResult<List<AgencyDto>>> Agencies()=>Respond(service.GetAgencies());
 [HttpPost("conversion")]public async Task<ActionResult<ServiceResult<ConversionDto>>> Convert(ConversionRequest request){request.Token=Token;return Respond(await service.Convert(request));}
 [HttpGet("merchants")]public ActionResult<ServiceResult<List<MerchantDto>>> Merchants()=>Respond(service.GetMerchants(new(){Token=Token}));
 [HttpPost("merchants")]public async Task<ActionResult<ServiceResult<MerchantDto>>> CreateMerchant(MerchantRequest request){request.Token=Token;return Respond(await service.CreateMerchant(request));}
 [HttpGet("qr/requests")]public ActionResult<ServiceResult<List<QrDto>>> Requests()=>Respond(service.ListQrRequests(new(){Token=Token}));
 [HttpPost("qr/requests")]public async Task<ActionResult<ServiceResult<QrDto>>> CreateQr(CreateQrRequest request){request.Token=Token;return Respond(await service.CreateQr(request));}
 [HttpPost("qr/resolve")]public ActionResult<ServiceResult<QrDto>> Resolve(QrQuery request){request.Token=Token;return Respond(service.ResolveQr(request));}
 [HttpPost("qr/requests/revoke")]public async Task<ActionResult<ServiceResult<QrDto>>> Revoke(QrQuery request){request.Token=Token;return Respond(await service.RevokeQr(request));}
 [HttpPost("qr/payments")]public async Task<ActionResult<ServiceResult<PaymentDto>>> Pay(PayQrRequest request){request.Token=Token;return Respond(await service.PayQr(request));}
 [HttpGet("qr/payments")]public ActionResult<ServiceResult<List<PaymentDto>>> Payments()=>Respond(service.GetPayments(new(){Token=Token}));
 [HttpGet("qr/payments/{paymentId}")]public ActionResult<ServiceResult<PaymentDto>> Payment(string paymentId)=>Respond(service.GetPayment(new(){Token=Token,PaymentId=paymentId}));
 [HttpPost("qr/payments/{paymentId}/reversal")]public async Task<ActionResult<ServiceResult<PaymentDto>>> Reverse(string paymentId)=>Respond(await service.ReversePayment(new(){Token=Token,PaymentId=paymentId}));
 [HttpGet("customer-details")]public ActionResult<ServiceResult<List<CustomerDetailsDto>>> Customers()=>Respond(service.GetCustomerDetails(new(){Token=Token}));
 [HttpPost("customer-details")]public async Task<ActionResult<ServiceResult<CustomerDetailsDto>>> CreateCustomer(CustomerWriteRequest request){request.Token=Token;return Respond(await service.RegisterCustomer(request));}
 [HttpPut("customer-details")]public async Task<ActionResult<ServiceResult<CustomerDetailsDto>>> UpdateCustomer(CustomerWriteRequest request){request.Token=Token;return Respond(await service.UpdateCustomer(request));}
}
