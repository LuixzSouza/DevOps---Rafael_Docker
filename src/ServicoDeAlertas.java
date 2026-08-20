import java.util.ArrayList;
import java.util.List;

// Padrao Singleton: uma unica instancia do servico em toda a aplicacao.
public class ServicoDeAlertas {

    private static ServicoDeAlertas instancia;

    private final List<Notificador> canais = new ArrayList<>();

    private ServicoDeAlertas() {
    }

    public static ServicoDeAlertas getInstancia() {
        if (instancia == null) {
            instancia = new ServicoDeAlertas();
        }
        return instancia;
    }

    public void registrar(Notificador canal) {
        canais.add(canal);
    }

    public void disparar(String mensagem) {
        for (Notificador canal : canais) {
            System.out.println("  " + canal.enviar(mensagem));
        }
    }
}
