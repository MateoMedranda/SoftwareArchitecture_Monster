using EurekaBank.Contracts;
using Microsoft.EntityFrameworkCore;
using Microsoft.Data.SqlClient;
namespace EurekaBank.Server;
public sealed class BankErrorMiddleware(RequestDelegate next,ILogger<BankErrorMiddleware> logger){
 public async Task InvokeAsync(HttpContext context){try{await next(context);}catch(Exception ex){
  if(context.Response.HasStarted)throw;
  logger.LogError(ex,"Falló una operación de EurekaBank: {Path}",context.Request.Path);
  bool conflict=ex is DbUpdateConcurrencyException||ex is SqlException{Number:1205}||ex.InnerException is SqlException{Number:1205};
  context.Response.Clear();context.Response.StatusCode=conflict?409:500;
  await context.Response.WriteAsJsonAsync(ServiceResult<object>.Fail(conflict?"CONFLICT":"DATABASE",conflict?"La operación está ocupada. Consulta el estado antes de reintentar.":"No se pudo completar la operación. Verifica la base de datos y vuelve a intentar."));
 }} }
