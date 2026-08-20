public class NotificadorEmail implements Notificador {
    @Override
    public String enviar(String mensagem) {
        return "[E-MAIL] " + mensagem;
    }
}
