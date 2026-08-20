# DevOps — Rafael | Containers e Docker

Atividade prática da disciplina de **DevOps** — UNIVAS (Universidade do Vale do Sapucaí), Pouso Alegre/MG.
Professor: **Raffael Carvalho** · Aula: *02 — Containers e Docker*

Uma aplicação Java (reaproveitada da matéria de **Design Patterns**) é compilada,
empacotada em um `.jar` e executada **dentro de um container Docker**, demonstrando
na prática o princípio *"Construa uma vez, execute em qualquer lugar"*.

![Java](https://img.shields.io/badge/Java-17-orange)
![Docker](https://img.shields.io/badge/Docker-29.2.0-blue)
![Status](https://img.shields.io/badge/pr%C3%A1tica-conclu%C3%ADda-success)

---

## 🎯 O problema que o Docker resolve

O slide 3 da aula abre com o clássico **"na minha máquina funciona..."**: o código
roda no notebook do desenvolvedor, mas quebra no servidor por causa de versão de
JDK diferente, biblioteca ausente ou variável de ambiente faltando.

Esta prática mostra a solução: o container carrega **o código + o runtime + as
bibliotecas + as configurações** em um pacote padronizado.

**A prova está na saída do programa** — o mesmo `App.jar`, dois ambientes:

| | Máquina host | Dentro do container |
|---|---|---|
| Sistema operacional | Windows 11 | Linux |
| Versão do Java | 17.0.18 (Temurin) | 17.0.19 |
| Hostname | `UNI-LABF-7465` | `977855fb7009` (ID do container) |
| Resultado | idêntico ✅ | idêntico ✅ |

---

## 📦 Estrutura do projeto

```
DevOps---Rafael_Docker/
├── src/                      # Código-fonte Java
│   ├── App.java                  → classe main
│   ├── Notificador.java          → interface (Strategy)
│   ├── NotificadorEmail.java     → estratégia concreta
│   ├── NotificadorSms.java       → estratégia concreta
│   └── ServicoDeAlertas.java     → Singleton
├── Manifest.txt              # Indica a classe main para o JAR
├── Dockerfile                # Receita da imagem
├── .dockerignore             # Mantém o contexto de build enxuto
├── ENTREGA.md                # Documento da entrega (com o parágrafo do exercício)
└── README.md
```

> `bin/` e `App.jar` não são versionados — são **artefatos de build**, gerados
> pelos comandos abaixo. Versionar código-fonte e ignorar artefato é a prática
> padrão em DevOps.

---

## 🧩 A aplicação Java (Design Patterns)

O programa simula um serviço de alertas e aplica dois padrões de projeto:

- **Strategy** — `Notificador` define o contrato e `NotificadorEmail` /
  `NotificadorSms` são estratégias intercambiáveis de envio.
- **Singleton** — `ServicoDeAlertas` garante uma única instância do serviço em
  toda a aplicação, via `getInstancia()`.

Ao rodar, ele imprime o SO, a versão do Java e o hostname — justamente para
evidenciar o isolamento do container.

---

## 🐳 O Dockerfile

```dockerfile
FROM eclipse-temurin:17-jre      # imagem base com o runtime Java 17
WORKDIR /usr/app                 # diretório de trabalho no container
COPY App.jar /usr/app/           # copia o JAR já compilado
CMD ["java", "-jar", "App.jar"]  # comando executado ao subir o container
```

> ⚠️ **Desvio em relação ao slide 13.** A aula usa `FROM openjdk:17-jdk-slim`,
> mas a imagem `openjdk` foi **oficialmente descontinuada** no Docker Hub e essa
> tag não existe mais — o build falha com `openjdk:17-jdk-slim: not found`.
> Foi usada a substituta recomendada pela própria Docker: **`eclipse-temurin:17-jre`**
> (Java 17 da Eclipse Adoptium). O resto do Dockerfile é idêntico ao da aula.
>
> Usar `-jre` em vez de `-jdk` também é intencional: o container só **executa** o
> JAR, não compila. Imagem menor, menos superfície de ataque.

Repare que a compilação acontece **fora** do Docker — exatamente o cenário
descrito no slide 12: o desenvolvedor (ou uma etapa anterior do CI) gera o JAR,
e o Docker apenas o executa.

---

## ▶️ Como reproduzir

**Pré-requisitos:** JDK 17+ e Docker instalados (com o Docker Desktop rodando).

```bash
# 1. Compilar o código
javac -d bin src/*.java

# 2. Criar o JAR com o manifesto
jar cfm App.jar Manifest.txt -C bin .

# 3. Confirmar se o manifesto foi embutido corretamente
unzip -p App.jar META-INF/MANIFEST.MF

# 4. (opcional) Testar fora do Docker
java -jar App.jar

# 5. Construir a imagem
docker build -t app-java-simples .

# 6. Rodar o container
docker run app-java-simples
```

### Saída esperada

```
=============================================
  App Java rodando DENTRO de um container!
=============================================
Java.......: 17.0.19
SO.........: Linux
Hostname...: 977855fb7009
---------------------------------------------
  [E-MAIL] Deploy concluido com sucesso!
  [SMS]    Deploy concluido com sucesso!
---------------------------------------------
Build once, run anywhere. :)
```

---

## ✅ Checklist da prática (slides 12 a 17)

| Passo do slide | Arquivo / comando | Status |
|---|---|:---:|
| Programa Java (Design Patterns) | `src/` — Strategy + Singleton | ✅ |
| 13 — Criar o Dockerfile | `Dockerfile` | ✅ |
| 14 — Criar o Manifest.txt | `Manifest.txt` (`Main-Class: App`) | ✅ |
| 15 — Compilar o código | `javac -d bin src/*.java` | ✅ |
| 15 — Criar o JAR com o manifesto | `jar cfm App.jar Manifest.txt -C bin .` | ✅ |
| 15 — Confirmar o manifesto embutido | `unzip -p App.jar META-INF/MANIFEST.MF` | ✅ |
| 16 — Construir a imagem | `docker build -t app-java-simples .` | ✅ |
| 16 — Rodar o container | `docker run app-java-simples` | ✅ |
| 17 — Parágrafo sobre uso na empresa | [`ENTREGA.md`](ENTREGA.md) | ✅ |
| 17 — Print da tela | `print-docker.png` | ⬜ |

---

## 💡 Por que isso importa numa empresa

Resumo do parágrafo pedido no exercício (versão completa em [`ENTREGA.md`](ENTREGA.md)):

- **Consistência** — o mesmo comportamento em Dev, Teste e Produção; acaba o
  retrabalho do time de Operações tentando replicar ambientes.
- **Imutabilidade** — o artefato aprovado nos testes é exatamente o que vai para
  produção, o que dá previsibilidade ao deploy e torna o rollback trivial.
- **Convivência** — vários projetos no mesmo servidor, cada um com sua versão de
  JDK e dependências, sem conflito.
- **Portabilidade** — a mesma imagem roda em AWS, Azure, GCP ou data center
  próprio, sem reconfiguração e sem lock-in de fornecedor.
- **Escalabilidade** — containers são leves e sobem em segundos, o que viabiliza
  orquestradores como o Kubernetes em picos de demanda (ex.: Black Friday) e
  pipelines de CI/CD com ambientes descartáveis e idênticos a cada build.

---

## 📚 Referência

Material da aula: `02-Containers e Docker.pdf` (slides do prof. Raffael Carvalho).
