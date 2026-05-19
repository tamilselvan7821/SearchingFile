package org.example;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.ScoreDoc;
import org.apache.lucene.search.TopDocs;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import java.nio.file.Paths;

public class Searcher {
    public static void main(String[] args) throws Exception{
        Directory directory = FSDirectory.open(Paths.get("index"));
        DirectoryReader reader = DirectoryReader.open(directory);
        IndexSearcher searcher = new IndexSearcher(reader);
        Analyzer analyzer = new StandardAnalyzer();

        QueryParser parser = new QueryParser("content", analyzer);
        Query query = parser.parse("java");

        TopDocs results = searcher.search(query,10);
        System.out.println("total docs : "+results.totalHits);
        System.out.println(results);
        for(ScoreDoc sd : results.scoreDocs){
            int id = sd.doc;
            System.out.println("id : "+id+" content : "+searcher.doc(id).get("content"));
        }
    }
}