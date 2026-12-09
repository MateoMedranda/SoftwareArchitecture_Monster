using Microsoft.Data.SqlClient;
namespace EurekaBank.Server;
public static class ConexionDB {
 public static string Build(IConfiguration config) {
  var full=config.GetConnectionString("EurekaBank");if(!string.IsNullOrWhiteSpace(full))return new SqlConnectionStringBuilder(full).ConnectionString;
  string Required(string key)=>string.IsNullOrWhiteSpace(config[key])?throw new InvalidOperationException($"Falta {key} en .development.env o en las variables del proceso."):config[key]!;
  int Number(string key,int fallback)=>int.TryParse(config[key],out var value)&&value>=0?value:fallback;
  bool Flag(string key,bool fallback)=>bool.TryParse(config[key],out var value)?value:fallback;
  return new SqlConnectionStringBuilder {
   DataSource=$"{Required("DB_HOST")},{Number("DB_PORT",1433)}",InitialCatalog=Required("DB_NAME"),UserID=Required("DB_USER"),Password=Required("DB_PASSWORD"),
   Encrypt=Flag("DB_ENCRYPT",true)?SqlConnectionEncryptOption.Mandatory:SqlConnectionEncryptOption.Optional,
   TrustServerCertificate=Flag("DB_TRUST_SERVER_CERTIFICATE",false),ConnectTimeout=Number("DB_CONNECT_TIMEOUT",15),Pooling=true,
   MinPoolSize=Number("DB_MIN_POOL",0),MaxPoolSize=Number("DB_MAX_POOL",20),PersistSecurityInfo=false,MultipleActiveResultSets=false,ApplicationName="EurekaBank.Mashup"
  }.ConnectionString;
 }
}
