package br.com.alura.screenmatch.principal;

import br.com.alura.screenmatch.model.Episodio;
import br.com.alura.screenmatch.models.DadosEpisodio;
import br.com.alura.screenmatch.models.DadosSerie;
import br.com.alura.screenmatch.models.DadosTemporada;
import br.com.alura.screenmatch.services.ConsumoApi;
import br.com.alura.screenmatch.services.ConverteDados;

import java.util.*;
import java.util.stream.Collectors;

public class Principal {


        private Scanner leitura = new Scanner(System.in);

        private ConsumoApi consumo = new ConsumoApi();
        private ConverteDados conversor = new ConverteDados();

        private final String ENDERECO = "https://www.omdbapi.com/?t=";
        private final String API_KEY = "&apikey=da60318c";

        public void exibeMenu() {
            System.out.println("Digite o nome da série para busca");
            var nomeSerie = leitura.nextLine();

            var json = consumo.obterDados(ENDERECO + nomeSerie.replace(" ", "+") + API_KEY);

            DadosSerie dados = conversor.obterDados(json, DadosSerie.class);
            System.out.println(dados);
            //"https://www.omdbapi.com/?t=gilmore+girls&season=" + i + "&apikey=da60318c"
            List<DadosTemporada> temporadas = new ArrayList<>();

            for (int i = 1; i <= dados.totalTemporadas(); i++) {
                json = consumo.obterDados(ENDERECO + nomeSerie.replace(" ", "+") + "&season=" + i + API_KEY);
                DadosTemporada dadosTemporada = conversor.obterDados(json, DadosTemporada.class);
                temporadas.add(dadosTemporada);
            }
            temporadas.forEach(System.out::println);


//    for(int i = 0; i < dados.totalTemporadas(); i++){
//        List<DadosEpisodio> episodiosTemporada = temporadas.get(i).episodios();
//        for(int j = 0; j < episodiosTemporada.size(); j++){
//            System.out.println(episodiosTemporada.get(j).titulo());
//        }
//    }
            temporadas.forEach(t -> t.episodios().forEach(e -> System.out.println(e.titulo())));


//        public void exibeMenu() {
//            List<String> nomes = Arrays.asList("Jaqueline", "Osorio", "Mario", "Antônia", "Katiusca");
//
//            nomes.stream()
//                    .sorted()
//                    .limit(3)
//                    .filter(n -> n.startsWith("K"))
//                    .map(n ->n.toUpperCase())
//                    .forEach(System.out::println);
//        }

            List<DadosEpisodio> dadosEpisodios = temporadas.stream()
                    .flatMap(t -> t.episodios().stream())
                    .collect(Collectors.toList());
//
//            dadosEpisodios.stream()
//                    .filter(e -> !e.avaliacao().equalsIgnoreCase("N/A") )
//                    .peek(e -> System.out.println("Primeiro filtro(N/A) " + e))
//                    .sorted(Comparator.comparing(DadosEpisodio::avaliacao).reversed())
//                    .peek(e -> System.out.println("Ordenação " + e))
//                    .limit(10)
//                    .peek(e -> System.out.println("Limite " + e))
//                    .map(e -> e.titulo().toUpperCase())
//                    .peek(e -> System.out.println("Mapeamento " + e))
//                    .forEach(System.out::print);

            List<Episodio> episodios = temporadas.stream()
                    .flatMap(t -> t.episodios().stream()
                            .map(d -> new Episodio(t.numero(), d))
                    ).collect(Collectors.toList());

            episodios.forEach(System.out::println);

//            System.out.println("Digite o trecho do titulo do episódio");
//            var trechoTitulo = leitura.nextLine();
//            Optional<Episodio> episodioBuscado = episodios.stream()
//                    .filter(e -> e.getTitulo().toUpperCase().contains(trechoTitulo.toUpperCase()))
//                    .findFirst()



//            if(episodioBuscado.isPresent()){
//                System.out.println("Episodio encontrado!");
//                System.out.println("Temporada: " + episodioBuscado.get().getTemporada());
//            } else {
//                System.out.println("Episodio não encontrado!");
//            }
//            System.out.println("Digite o trecho do titulo do episódio");
//            var trechoTitulo = leitura.nextLine();
//            List<Episodio> episodiosEncontrados = episodios.stream()
//                    .filter(e -> e.getTitulo().toUpperCase().contains(trechoTitulo.toUpperCase()))
//                    .collect(Collectors.toList());
//
//            if(episodiosEncontrados.isEmpty()){
//                System.out.println("Nenhum episodio encontrado");
//
//            } else{
//                episodiosEncontrados.forEach(e ->System.out.println(
//                        "Temporada: " + e.getTemporada() + " - " + e.getTitulo()));
//
//            }


//            System.out.println("A partir de que ano você ver os episódios?");
//            var ano = leitura.nextLine();
//
//
//            LocalDate dataBusca = LocalDate.of(Integer.parseInt(ano), 1, 1);
//
//            DateTimeFormatter formatador = DateTimeFormatter.ofPattern("dd/MM/yyyy");
//
//            episodios.stream()
//                    .filter(e -> e.getDataLancamento() != null && e.getDataLancamento().isAfter(dataBusca))
//                    .forEach(e -> System.out.println(
//                            "Temporada: " + e.getTemporada() +
//                            " Episodio: " + e.getTitulo() +
//                            " Data lancamento: " + e.getDataLancamento().format(formatador)));
//
//
//
//            }

            Map<Integer, Double> avaliacoesPorTemporada = episodios.stream()
                    .filter(e -> e.getAvaliacao() > 0.0)
                    .collect(Collectors.groupingBy(Episodio::getTemporada,
                            Collectors.averagingDouble(Episodio::getAvaliacao)));
            System.out.println(avaliacoesPorTemporada);


            DoubleSummaryStatistics est =  episodios.stream()
                    .filter(e -> e.getAvaliacao() > 0.0)
                    .collect(Collectors.summarizingDouble(Episodio::getAvaliacao));

            System.out.println("Média " + est.getAverage());
            System.out.println("Melhor episódio " + est.getMax());
            System.out.println("Pior episódio " + est.getMin());
            System.out.println("Quantidade " + est.getCount());
    }
}

