using EurekaBank.Contracts;
namespace EurekaBank.Mobile;
public partial class MainPage {
 private async void OpenMashup(object sender,EventArgs e){var mode=(sender as Button)?.CommandParameter?.ToString()??"QR";if(mode=="AGENCIES"){await Navigation.PushModalAsync(new NavigationPage(new AgencyMapPage(controlador)));return;}if(controlador.Sesion==null){await DisplayAlertAsync("Acceso","Inicia sesión para continuar.","Aceptar");return;}await Navigation.PushModalAsync(new NavigationPage(new MashupPage(controlador,mode)));}
}
