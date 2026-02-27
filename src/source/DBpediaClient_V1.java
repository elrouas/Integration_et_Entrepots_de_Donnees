package source;

import org.apache.jena.query.*;
import org.apache.jena.rdf.model.RDFNode;

import java.util.ArrayList;

public class DBpediaClient_V1 {

    public static ArrayList<ArrayList<String>> getMoviesDetails(String movieTitle) {
        ArrayList<ArrayList<String>> moviesDetails = new ArrayList<>(3);

        // Requête SPARQL pour récupérer les réalisateurs du film
        String queryStringDirectors = "PREFIX dbo: <http://dbpedia.org/ontology/>\n"
                + "PREFIX foaf: <http://xmlns.com/foaf/0.1/>\n"
                + "PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>\n"
                + "PREFIX dbp: <http://dbpedia.org/property/>\n"
                + "SELECT DISTINCT ?value WHERE {\n"
                + "  ?film a dbo:Film ;\n"
                + "    foaf:name \"" + movieTitle + "\"@en .\n"
                + "{"
                + "    ?film dbo:director ?d .\n"
                + "} UNION {"
                + "    ?film dbp:director ?d .\n"
                + "}"
                + "{"
                + "    ?d foaf:name ?directorName .\n"
                + "} UNION {"
                + "    ?d rdfs:label ?directorName .\n"
                + "} UNION {"
                + "    ?d dbp:name ?directorName .\n"
                + "}"
                + "  FILTER (lang(?directorName) = 'en')\n"
                + "BIND (STR(?directorName) AS ?value)\n"
                + "}";

        // Requête SPARQL pour récupérer les acteurs du film
        String queryStringActors = "PREFIX dbo: <http://dbpedia.org/ontology/>\n"
                + "PREFIX foaf: <http://xmlns.com/foaf/0.1/>\n"
                + "PREFIX dbp: <http://dbpedia.org/property/>\n"
                + "PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>\n"
                + "SELECT DISTINCT ?value WHERE {\n"
                + "  ?film a dbo:Film ;\n"
                + "    foaf:name \"" + movieTitle + "\"@en .\n"
                + "{"
                + "    ?film dbo:starring ?a .\n"
                + "} UNION {"
                + "    ?film dbp:starring ?a .\n"
                + "}"
                + "{"
                + "    ?a foaf:name ?actorName .\n"
                + "} UNION {"
                + "    ?a rdfs:label ?actorName .\n"
                + "} UNION {"
                + "    ?a dbp:name ?actorName .\n"
                + "}"
                + "  FILTER (lang(?actorName) = 'en')\n"
                + "BIND (STR(?actorName) AS ?value)\n"
                + "}";

        // Requête SPARQL pour récupérer les producteurs du film
        String queryStringProducers = "PREFIX dbo: <http://dbpedia.org/ontology/>\n"
                + "PREFIX foaf: <http://xmlns.com/foaf/0.1/>\n"
                + "PREFIX dbp: <http://dbpedia.org/property/>\n"
                + "PREFIX rdfs: <http://www.w3.org/2000/01/rdf-schema#>\n"
                + "SELECT DISTINCT ?value WHERE {\n"
                + "  ?film a dbo:Film ;\n"
                + "    foaf:name \"" + movieTitle + "\"@en .\n"
                + "{"
                + "    ?film dbo:producer ?p .\n"
                + "} UNION {"
                + "    ?film dbp:producer ?p .\n"
                + "} UNION {"
                + "    ?film dbp:producers ?producerName .\n"
                + "}"
                + "{"
                + "    ?p foaf:name ?producerName .\n"
                + "} UNION {"
                + "    ?p rdfs:label ?producerName .\n"
                + "} UNION {"
                + "    ?p dbp:name ?producerName .\n"
                + "}"
                + "  FILTER (lang(?producerName) = 'en')\n"
                + "BIND (STR(?producerName) AS ?value)\n"
                + "}";

//        System.out.println(queryStringActors);
//        System.out.println(queryStringDirectors);
        System.out.println(queryStringProducers);

        // Exécuter les requêtes SPARQL et récupérer les résultats
        ArrayList<String> directors = executeQueryAndGetResults(queryStringDirectors);
        ArrayList<String> actors = executeQueryAndGetResults(queryStringActors);
        ArrayList<String> producers = executeQueryAndGetResults(queryStringProducers);

        // Ajouter les détails du film à la liste
        moviesDetails.add(actors);
        moviesDetails.add(directors);
        moviesDetails.add(producers);

        return moviesDetails;
    }

    // Méthode pour exécuter une requête SPARQL et retourner les résultats sous forme de liste de chaînes de caractères
    private static ArrayList<String> executeQueryAndGetResults(String queryString) {
        ArrayList<String> resultsList = new ArrayList<>();

        // Créer un objet Query
        Query query = QueryFactory.create(queryString);

        // Créer un objet QueryExecution pour exécuter la requête SPARQL sur DBpedia
        try (QueryExecution qexec = QueryExecutionFactory.sparqlService("http://dbpedia.org/sparql", query)) {
            // Exécuter la requête et obtenir le ResultSet
            ResultSet results = qexec.execSelect();

            // Parcourir les résultats et ajouter les valeurs à la liste
            while (results.hasNext()) {
                QuerySolution soln = results.nextSolution();
                RDFNode value = soln.get("?value");
                if (value != null && !value.toString().equals("")) {
                    resultsList.add(value.toString());
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return resultsList;
    }


}
