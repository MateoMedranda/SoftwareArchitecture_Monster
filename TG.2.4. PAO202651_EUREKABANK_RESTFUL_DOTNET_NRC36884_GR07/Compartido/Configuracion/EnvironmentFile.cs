using System;
using System.IO;
namespace EurekaBank.Configuration;
/// <summary>Un archivo por proyecto; las variables del proceso tienen prioridad.</summary>
public static class EnvironmentFile {
 public static void Load() {
  string? path=Environment.GetEnvironmentVariable("EUREKABANK_ENV_FILE");
  if(!string.IsNullOrWhiteSpace(path)&&!File.Exists(path))throw new InvalidOperationException("No existe EUREKABANK_ENV_FILE.");
  if(string.IsNullOrWhiteSpace(path)) {
   foreach(var start in new[]{Directory.GetCurrentDirectory(),AppContext.BaseDirectory}){
    var dir=new DirectoryInfo(start);
    for(int i=0;dir!=null&&i<8;i++,dir=dir.Parent){var candidate=Path.Combine(dir.FullName,".development.env");if(File.Exists(candidate)){path=candidate;break;}}
    if(path!=null)break;
   }
  }
  if(path==null)return;
  foreach(var raw in File.ReadLines(path)){
   var line=raw.Trim();if(line.Length==0||line.StartsWith('#'))continue;
   if(line.StartsWith("export "))line=line[7..].Trim();
   int equals=line.IndexOf('=');if(equals<=0)continue;
   var key=line[..equals].Trim();var value=line[(equals+1)..].Trim();
   if(value.Length>=2&&((value[0]=='"'&&value[^1]=='"')||(value[0]=='\''&&value[^1]=='\'')))value=value[1..^1];
   if(Environment.GetEnvironmentVariable(key)==null)Environment.SetEnvironmentVariable(key,value);
  }
 }
}
