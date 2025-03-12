import br.edu.fatecpg.consultacep.model.Endereco;
import br.edu.fatecpg.consultacep.service.API;
import com.google.gson.Gson;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.BufferedReader;
import java.util.Scanner;
import br.edu.fatecpg.consultacep.service.DateTime;

public class Main {
    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);

        while (true) {
            System.out.println("\n--- Menu de Consulta de CEP ---");
            System.out.println("1. Consultar CEP");
            System.out.println("2. Listar CEPs Consultados");
            System.out.println("3. Sair");
            System.out.print("Escolha uma opção: ");

            int opcao = scan.nextInt();
            scan.nextLine(); // Consumir a nova linha

            if (opcao == 1) {
                System.out.print("Digite o CEP (apenas números): ");
                String cep = scan.nextLine();

                if (!validarCEP(cep)) {
                    System.out.println("CEP inválido. O CEP deve conter 8 dígitos.");
                    continue;
                }

                String url = String.format("https://viacep.com.br/ws/%s/json/", cep);
                try {
                    String resp = API.obterDados(url);

                    Gson gson = new Gson();
                    Endereco endereco = gson.fromJson(resp, Endereco.class);

                    if (endereco.getCep() == null) {
                        System.out.println("CEP não encontrado.");
                    } else {
                        System.out.println("\nEndereço encontrado:");
                        System.out.println("CEP: " + endereco.getCep());
                        System.out.println("Logradouro: " + endereco.getLogradouro());
                        System.out.println("Complemento: " + endereco.getComplemento());
                        System.out.println("Bairro: " + endereco.getBairro());
                        System.out.println("Cidade: " + endereco.getCidade());

                        String hora = DateTime.obterHoraZona();

                        try (FileWriter fw = new FileWriter("cep.log", true)) {
                            fw.write(endereco.toString() + " - " + hora + "\n");
                            System.out.println("\nConsulta registrada no log com sucesso.");
                        } catch (IOException e) {
                            System.out.println("Erro ao gravar no arquivo de log: " + e.getMessage());
                        }
                    }
                } catch (IOException | InterruptedException e) {
                    System.out.println("Erro ao consultar a API: " + e.getMessage());
                }
            } else if (opcao == 2) {
                System.out.println("\n--- CEPs Consultados ---");
                try (FileReader fr = new FileReader("cep.log");
                     BufferedReader br = new BufferedReader(fr)) {
                    String linha;
                    while ((linha = br.readLine()) != null) {
                        System.out.println(linha);
                    }
                } catch (IOException e) {
                    System.out.println("Erro ao ler o arquivo de log: " + e.getMessage());
                }
            } else if (opcao == 3) {
                System.out.println("Saindo...");
                break;
            } else {
                System.out.println("Opção inválida. Tente novamente.");
            }
        }

        scan.close();
    }

    private static boolean validarCEP(String cep) {
        // Remove qualquer caractere que não seja dígito
        cep = cep.replaceAll("[^0-9]", "");
        // Verifica se o CEP tem 8 dígitos
        return cep.length() == 8;
    }
}