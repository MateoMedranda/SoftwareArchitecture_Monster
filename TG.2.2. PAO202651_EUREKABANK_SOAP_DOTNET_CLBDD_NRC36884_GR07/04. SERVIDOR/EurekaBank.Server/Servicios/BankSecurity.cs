using System.Security.Cryptography;
using System.Text;
using Microsoft.AspNetCore.Identity;
using Microsoft.EntityFrameworkCore;
namespace EurekaBank.Server;
public static class PasswordSecurity {
 private static readonly PasswordHasher<User> Hasher=new();
 public static string Hash(User user,string password)=>Hasher.HashPassword(user,password);
 public static bool VerifyAndUpgrade(User user,string password){
  try{
   if(user.PasswordHash.Length==64&&user.PasswordHash.All(Uri.IsHexDigit)){
    var expected=Convert.FromHexString(user.PasswordHash);var actual=SHA256.HashData(Encoding.UTF8.GetBytes(password));
    if(!CryptographicOperations.FixedTimeEquals(expected,actual))return false;
    user.PasswordHash=Hash(user,password);return true;
   }
   var result=Hasher.VerifyHashedPassword(user,user.PasswordHash,password);
   if(result==PasswordVerificationResult.SuccessRehashNeeded)user.PasswordHash=Hash(user,password);
   return result!=PasswordVerificationResult.Failed;
  }catch(FormatException){return false;}catch(ArgumentException){return false;}
 }
}
public static class BankRules {
 public static void Normalize(object value){foreach(var p in value.GetType().GetProperties())if(p.PropertyType==typeof(string)&&p.CanWrite&&p.GetValue(value)==null)p.SetValue(value,"");}
 public const decimal Maximum=9999999999999.99m;
 public static bool Money(decimal n)=>n>0&&n<=Maximum&&decimal.Round(n,2)==n;
}
public static class BankSecurity {
 public static User? Authorize(EurekaDbContext db,string? token){
  if(string.IsNullOrWhiteSpace(token))return null;
  var minutes=int.TryParse(Environment.GetEnvironmentVariable("SESSION_TTL_MINUTES"),out var m)&&m>0?m:60;
  var since=DateTime.UtcNow.AddMinutes(-minutes);
  return db.Users.AsNoTracking().Include(x=>x.Role).SingleOrDefault(u=>db.Tokens.Any(t=>t.Value==token&&t.Status=="ACTIVO"&&t.UserId==u.Id&&t.CreatedAt>=since));
 }
 public static bool IsAdmin(User u)=>u.Role?.Name=="ADMIN";
}
public static class AccountLocks {
 public static List<Account> ByNumbers(EurekaDbContext db,params string[] numbers){
  var ids=new List<string>();
  foreach(var number in numbers){var id=db.Accounts.FromSqlInterpolated($"SELECT * FROM dbo.CUENTA WITH (READUNCOMMITTED) WHERE CUENTA_NUMERO={number} OR CUENTA_ID={number}").AsNoTracking().Select(a=>a.Id).SingleOrDefault();if(id!=null)ids.Add(id);}
  return ByIds(db,ids.ToArray());
 }
 public static List<Account> ByIds(EurekaDbContext db,params string[] ids){
  var result=new List<Account>();
  foreach(var id in ids.Distinct().Order(StringComparer.Ordinal)){
   var account=db.Accounts.FromSqlInterpolated($"SELECT * FROM dbo.CUENTA WITH (UPDLOCK,HOLDLOCK,ROWLOCK) WHERE CUENTA_ID={id}").SingleOrDefault();
   if(account!=null){db.Entry(account).Reload();result.Add(account);}
  }
  return result;
 }
}
