public class App {

    public static void main(String[] args) {
        System.out.println("=============================================");
        System.out.println("  App Java rodando DENTRO de um container!");
        System.out.println("=============================================");
        System.out.println("Java.......: " + System.getProperty("java.version"));
        System.out.println("SO.........: " + System.getProperty("os.name"));
        System.out.println("Hostname...: " + hostname());
        System.out.println("---------------------------------------------");

        ServicoDeAlertas servico = ServicoDeAlertas.getInstancia();
        servico.registrar(new NotificadorEmail());
        servico.registrar(new NotificadorSms());
        servico.disparar("Deploy concluido com sucesso!");

        System.out.println("---------------------------------------------");
        System.out.println("Build once, run anywhere. :)");
    }

    private static String hostname() {
        try {
            return java.net.InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "desconhecido";
        }
    }
}
