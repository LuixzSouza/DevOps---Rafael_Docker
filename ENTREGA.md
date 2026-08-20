# Exercicio em grupo - Containers e Docker

**Disciplina:** DevOps - UNIVAS / Pouso Alegre-MG
**Professor:** Raffael Carvalho
**Aluno:** Luiz Antonio de Souza

---

## 1. Aplicacao utilizada

Programa Java reaproveitado da materia de **Design Patterns**, que aplica dois
padroes de projeto:

- **Strategy** (`Notificador`, `NotificadorEmail`, `NotificadorSms`) - canais de
  notificacao intercambiaveis.
- **Singleton** (`ServicoDeAlertas`) - uma unica instancia do servico de alertas
  em toda a aplicacao.

Estrutura do projeto:

```
raphael_dev-ops/
├── src/                 # codigo-fonte Java
│   ├── App.java             (classe main)
│   ├── Notificador.java
│   ├── NotificadorEmail.java
│   ├── NotificadorSms.java
│   └── ServicoDeAlertas.java
├── bin/                 # .class gerados pelo javac
├── Manifest.txt         # indica a classe main
├── Dockerfile           # receita da imagem
└── App.jar              # artefato final empacotado
```

## 2. Manifest.txt

```
Main-Class: App
```

## 3. Dockerfile

```dockerfile
FROM eclipse-temurin:17-jre
WORKDIR /usr/app
COPY App.jar /usr/app/
CMD ["java", "-jar", "App.jar"]
```

> **Observação:** o slide usa `FROM openjdk:17-jdk-slim`. Essa imagem foi
> oficialmente descontinuada no Docker Hub e a tag não existe mais, o que faz o
> `docker build` falhar com *"openjdk:17-jdk-slim: not found"*. Foi usada a
> imagem substituta recomendada pela própria Docker, `eclipse-temurin:17-jre`
> (Java 17 da Eclipse Adoptium). O restante do Dockerfile é idêntico ao da aula.

## 4. Comandos executados (slides 15 e 16)

```bash
# Compilar o codigo
javac -d bin src/*.java

# Criar o JAR com o manifesto
jar cfm App.jar Manifest.txt -C bin .

# Confirmar se o manifesto foi embutido corretamente
unzip -p App.jar META-INF/MANIFEST.MF

# Construir e rodar o Docker
docker build -t app-java-simples .
docker run app-java-simples
```

## 5. Saída obtida

Saída real do comando `docker run app-java-simples`:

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

Repare na prova do isolamento: a máquina host é **Windows 11 com Java 17.0.18**,
enquanto o container reporta **Linux com Java 17.0.19** e um hostname próprio
(`977855fb7009`, o ID do container). O mesmo `App.jar` roda igual nos dois
ambientes — é exatamente o "Construa uma vez, execute em qualquer lugar" do slide 7.

## 6. Parágrafo - onde essa abordagem é útil em uma empresa

> A abordagem com Docker resolve, na prática, o clássico problema do "na minha
> máquina funciona": ao empacotar o código, o runtime do Java, as bibliotecas e
> as configurações dentro de uma mesma imagem, a empresa garante que a aplicação
> se comporte de forma idêntica nas máquinas dos desenvolvedores, no ambiente de
> testes e em produção, eliminando as horas que o time de Operações gastaria
> tentando replicar ambientes. Isso é especialmente útil em empresas com vários
> desenvolvedores e múltiplos projetos convivendo no mesmo servidor, porque cada
> aplicação carrega sua própria versão de JDK e de dependências sem conflitar com
> as demais. Como a imagem é imutável, o artefato aprovado nos testes é exatamente
> o mesmo que vai para produção, o que dá previsibilidade ao deploy e facilita o
> rollback: basta subir de novo a versão anterior da imagem. A portabilidade
> permite mover a mesma imagem entre AWS, Azure, Google Cloud ou um data center
> próprio sem reconfiguração, evitando dependência de um único fornecedor. Por
> fim, por serem leves e iniciarem em segundos, os containers permitem rodar
> muito mais instâncias por servidor do que máquinas virtuais e são o requisito
> básico para orquestradores como o Kubernetes, que escalam a aplicação
> automaticamente conforme a demanda — algo essencial em datas de pico, como uma
> Black Friday, e em pipelines de CI/CD, onde cada build sobe um ambiente
> descartável e idêntico para rodar os testes.

## 7. Print da tela

![Print do último comando executado no Docker](print-docker.png)
