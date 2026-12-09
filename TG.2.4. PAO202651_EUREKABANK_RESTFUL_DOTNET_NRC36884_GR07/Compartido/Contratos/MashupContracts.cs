using System.Runtime.Serialization;
namespace EurekaBank.Contracts;
[DataContract] public sealed class ConversionRequest {
 [DataMember(Order=1)] public string Token {get;set;}="";
 [DataMember(Order=2)] public decimal Amount {get;set;}
 [DataMember(Order=3)] public string From {get;set;}="USD";
 [DataMember(Order=4)] public string To {get;set;}="EUR";
}
[DataContract] public sealed class ConversionDto {
 [DataMember(Order=1)] public decimal Amount {get;set;}
 [DataMember(Order=2)] public string From {get;set;}="";
 [DataMember(Order=3)] public string To {get;set;}="";
 [DataMember(Order=4)] public decimal Rate {get;set;}
 [DataMember(Order=5)] public decimal Result {get;set;}
 [DataMember(Order=6)] public string Date {get;set;}="";
}
[DataContract] public sealed class AgencyDto {
 [DataMember(Order=1)] public long Id {get;set;}
 [DataMember(Order=2)] public string Codigo {get;set;}="";
 [DataMember(Order=3)] public string Nombre {get;set;}="";
 [DataMember(Order=4)] public string Direccion {get;set;}="";
 [DataMember(Order=5)] public string Ciudad {get;set;}="";
 [DataMember(Order=6)] public string Provincia {get;set;}="";
 [DataMember(Order=7)] public string Telefono {get;set;}="";
 [DataMember(Order=8)] public string Horario {get;set;}="";
 [DataMember(Order=9)] public string Servicios {get;set;}="";
 [DataMember(Order=10)] public double Latitud {get;set;}
 [DataMember(Order=11)] public double Longitud {get;set;}
}
[DataContract] public sealed class MerchantDto {
 [DataMember(Order=1)] public string Id {get;set;}="";
 [DataMember(Order=2)] public string Name {get;set;}="";
 [DataMember(Order=3)] public string TaxId {get;set;}="";
 [DataMember(Order=4)] public string ReceiverNumber {get;set;}="";
 [DataMember(Order=5)] public bool Active {get;set;}
 [DataMember(Order=6)] public string Address {get;set;}="";
 [DataMember(Order=7)] public string Phone {get;set;}="";
 [DataMember(Order=8)] public string Email {get;set;}="";
}
[DataContract] public sealed class MerchantRequest {
 [DataMember(Order=1)] public string Token {get;set;}="";
 [DataMember(Order=2)] public string Name {get;set;}="";
 [DataMember(Order=3)] public string TaxId {get;set;}="";
 [DataMember(Order=4)] public string ReceiverNumber {get;set;}="";
 [DataMember(Order=5)] public string Address {get;set;}="";
 [DataMember(Order=6)] public string Phone {get;set;}="";
 [DataMember(Order=7)] public string Email {get;set;}="";
}
[DataContract] public sealed class CreateQrRequest {
 [DataMember(Order=1)] public string Token {get;set;}="";
 [DataMember(Order=2)] public string MerchantId {get;set;}="";
 [DataMember(Order=3)] public decimal Amount {get;set;}
 [DataMember(Order=4)] public int Minutes {get;set;}=10;
}
[DataContract] public sealed class QrQuery {
 [DataMember(Order=1)] public string Token {get;set;}="";
 [DataMember(Order=2)] public string QrToken {get;set;}="";
}
[DataContract] public sealed class QrDto {
 [DataMember(Order=1)] public string Id {get;set;}="";
 [DataMember(Order=2)] public string QrToken {get;set;}="";
 [DataMember(Order=3)] public string Merchant {get;set;}="";
 [DataMember(Order=4)] public string ReceiverMasked {get;set;}="";
 [DataMember(Order=5)] public decimal Amount {get;set;}
 [DataMember(Order=6)] public string Currency {get;set;}="USD";
 [DataMember(Order=7)] public DateTime ExpiresAt {get;set;}
 [DataMember(Order=8)] public string Status {get;set;}="";
 [DataMember(Order=9)] public string Content {get;set;}="";
 [DataMember(Order=10)] public string ImageBase64 {get;set;}="";
}
[DataContract] public sealed class PayQrRequest {
 [DataMember(Order=1)] public string Token {get;set;}="";
 [DataMember(Order=2)] public string QrToken {get;set;}="";
 [DataMember(Order=3)] public string SourceNumber {get;set;}="";
 [DataMember(Order=4)] public string IdempotencyKey {get;set;}="";
}
[DataContract] public sealed class PaymentQuery {
 [DataMember(Order=1)] public string Token {get;set;}="";
 [DataMember(Order=2)] public string PaymentId {get;set;}="";
}
[DataContract] public sealed class PaymentDto {
 [DataMember(Order=1)] public string Id {get;set;}="";
 [DataMember(Order=2)] public string Reference {get;set;}="";
 [DataMember(Order=3)] public string Merchant {get;set;}="";
 [DataMember(Order=4)] public string SourceNumber {get;set;}="";
 [DataMember(Order=5)] public decimal Amount {get;set;}
 [DataMember(Order=6)] public string Currency {get;set;}="USD";
 [DataMember(Order=7)] public string Status {get;set;}="";
 [DataMember(Order=8)] public DateTime CreatedAt {get;set;}
 [DataMember(Order=9)] public decimal BalanceAfter {get;set;}
}
[DataContract] public sealed class CustomerDetailsDto {
 [DataMember(Order=1)] public string Id {get;set;}="";
 [DataMember(Order=2)] public string UserName {get;set;}="";
 [DataMember(Order=3)] public string FirstName {get;set;}="";
 [DataMember(Order=4)] public string LastName {get;set;}="";
 [DataMember(Order=5)] public string Phone {get;set;}="";
 [DataMember(Order=6)] public string Email {get;set;}="";
 [DataMember(Order=7)] public string Identification {get;set;}="";
}
[DataContract] public sealed class CustomerWriteRequest {
 [DataMember(Order=1)] public string Token {get;set;}="";
 [DataMember(Order=2)] public string Id {get;set;}="";
 [DataMember(Order=3)] public string UserName {get;set;}="";
 [DataMember(Order=4)] public string FirstName {get;set;}="";
 [DataMember(Order=5)] public string LastName {get;set;}="";
 [DataMember(Order=6)] public string Phone {get;set;}="";
 [DataMember(Order=7)] public string Email {get;set;}="";
 [DataMember(Order=8)] public string Identification {get;set;}="";
 [DataMember(Order=9)] public string Password {get;set;}="";
}
