using EurekaBank.Contracts;
namespace EurekaBank.Web.Models;
public sealed class TallerViewModel {
 public string Name{get;set;}="";public string Role{get;set;}="VISITANTE";public string? Error{get;set;}
 public bool IsStaff=>Role is "ADMIN"or"CAJERO";public bool IsAdmin=>Role=="ADMIN";
 public string FirstName=>string.IsNullOrWhiteSpace(Name)?"Visitante":Name.Split(' ',StringSplitOptions.RemoveEmptyEntries)[0];
 public string Initial=>FirstName[..1].ToUpperInvariant();
 public ProfileDto? Profile{get;set;}public List<AccountDto> Accounts{get;set;}=[];
 public List<AccountDto> OwnAccounts=>Profile?.Accounts??[];
 public List<CustomerDto> Customers{get;set;}=[];public List<MovementDto> Movements{get;set;}=[];
 public List<PaymentDto> Payments{get;set;}=[];public List<MerchantDto> Merchants{get;set;}=[];public List<QrDto> Qrs{get;set;}=[];public List<CustomerDetailsDto> CustomerDetails{get;set;}=[];
 public CustomerWriteRequest Customer{get;set;}=new();public MerchantRequest Merchant{get;set;}=new();
 public QrDto? Qr{get;set;}public QrDto? GeneratedQr{get;set;}public PaymentDto? Payment{get;set;}public ConversionDto? Conversion{get;set;}
 public string SourceNumber{get;set;}="";public string DestinationNumber{get;set;}="";public string Amount{get;set;}="";public string AccountNumber{get;set;}="";public string Currency{get;set;}="EUR";public string IdempotencyKey{get;set;}="";
 public static string Label(AccountDto a)=>$"{a.Number} · $ {a.Balance.ToString("N2",System.Globalization.CultureInfo.InvariantCulture)}{(a.Status=="ACTIVA"?"":" · "+a.Status)}";
}
