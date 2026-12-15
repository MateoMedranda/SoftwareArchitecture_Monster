package ec.edu.monster.modelos
data class Partido(val codigo:String,val local:String,val visitante:String,val fecha:String,val estadio:String)
data class Asiento(val codigo:String,val fila:String,val numero:String,val estado:String,val localidad:String,val precio:Double=0.0)
