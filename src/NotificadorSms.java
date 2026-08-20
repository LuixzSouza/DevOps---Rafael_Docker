public class NotificadorSms implements Notificador {
    @Override
    public String enviar(String mensagem) {
        return "[SMS]    " + mensagem;
    }
}
