package org.example;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.*;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;
import org.apache.tika.Tika;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collection;
import java.util.UUID;

public class Indexer {
    private static final String UPLOAD_DIR = "/home/tamilselvan/tamil/balasan/searchingfile/uploads";
    public static void main(String[] args) throws Exception {
        //Path indexPath = Paths.get("index");
//        Directory directory = FSDirectory.open(Paths.get("/home/tamilselvan/tamil/balasan/searchingfile/data/lucene_index"));
//        Analyzer analyzer = new StandardAnalyzer();
//        IndexWriterConfig config = new IndexWriterConfig(analyzer);
//        IndexWriter writer = new IndexWriter(directory, config);
//        Document doc1 = new Document();
//        doc1.add(new TextField("content", "today css seminar", Field.Store.YES));
//        writer.addDocument(doc1);
//        String[] arr = FSDirectory.listAll(indexPath);
//        System.out.println(Arrays.deepToString(arr));
//        Document doc1 = new Document();
//        doc1.add(new TextField("content", "today css seminar", Field.Store.YES));
//        arr = FSDirectory.listAll(indexPath);
//        System.out.println(Arrays.deepToString(arr));
//        writer.addDocument(doc1);
//        arr = FSDirectory.listAll(indexPath);
//        System.out.println(Arrays.deepToString(arr));


//        Document doc2 = new Document();
//        doc2.add(new TextField("content", "pythons is power", Field.Store.YES));
//        writer.addDocument(doc2);
//        Document doc3 = new Document();
//        doc3.add(new TextField("content", "java is more power", Field.Store.YES));
//        writer.addDocument(doc3);

//        writer.close();
//        System.out.println("writing process completed.... ");
        try{
            File uploadFile = new File("/home/tamilselvan/Downloads/temp.txt");
            String content = extractFile(uploadFile);
            Document doc2 = new Document();
            doc2.add(new TextField("content", content,Field.Store.YES));
            Directory directory = FSDirectory.open(Paths.get("index"));
            IndexWriterConfig config = new IndexWriterConfig(new StandardAnalyzer());
            IndexWriter writer = new IndexWriter(directory, config);
            writer.addDocument(doc2);
        }
        catch (Exception e){
            e.printStackTrace();
        }
    }
    private static String extractFile(File uploadFile) throws Exception{
        Tika tika = new Tika();
        return tika.parseToString(uploadFile);
    }

    public static Long raiseTicket(String userId, String subject, String description) throws Exception{
        File mainDir = new File(UPLOAD_DIR);
        if (!mainDir.exists()) mainDir.mkdir();
        // connection.setAutoCommit(false);

        //store ticket in sql
        Class.forName("com.mysql.cj.jdbc.Driver");
        Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/searchingfile", "root","Tamizh@7821");
        String ticketSql = "INSERT INTO tickets (user_id, subject, description) VALUES (?, ?, ?)";
        PreparedStatement ticketPs = connection.prepareStatement(ticketSql, Statement.RETURN_GENERATED_KEYS);
        ticketPs.setString(1, userId);
        ticketPs.setString(2, subject);
        ticketPs.setString(3, description);
        ticketPs.executeUpdate();

        ResultSet rs = ticketPs.getGeneratedKeys();
        rs.next();
        long ticketId = rs.getLong(1);

        LocalDate date = LocalDate.now();
        String folderPath = String.format("%s/%d/%02d/%s/%d", UPLOAD_DIR, date.getYear(), date.getMonthValue(),userId, ticketId);
        File dir = new File(folderPath);
        if(!dir.exists())dir.mkdirs();

            String originalName = "temp.txt";
            String stored_name = UUID.randomUUID()+"_"+originalName;
            String fullPath = folderPath+"/"+stored_name;

            //store file metadata in sql
            String fileSql = "INSERT INTO ticket_files (ticket_id, user_id, original_name, stored_name, file_path, mime_type, file_size)VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement fsql = connection.prepareStatement(fileSql);
            fsql.setLong(1,ticketId);
            fsql.setString(2, userId);
            fsql.setString(3,originalName);
            fsql.setString(4, stored_name);
            fsql.setString(5, fullPath);
            fsql.setString(6, "txt/plain");
            fsql.setLong(7, 1234);
            fsql.executeUpdate();

            File uploadFile = new File("/home/tamilselvan/Downloads/temp.txt");
            String fileText =extractFile(uploadFile);
            indexFile(ticketId, userId, originalName, stored_name, fullPath, fileText);

        //  connection.commit();
        return ticketId;
    }

    private static void  indexFile(long ticketId, String userId, String originalName, String storedName, String fullPath, String fileText)throws IOException {
//        File indexFolder = new File("/home/tamilselvan/tamil/balasan/searchingfile/data/lucene_index");
//        if (!indexFolder.exists()) indexFolder.mkdirs();
        Directory directory = FSDirectory.open(Paths.get("/home/tamilselvan/tamil/balasan/searchingfile/data/lucene_index"));
        IndexWriterConfig config = new IndexWriterConfig(new StandardAnalyzer());
        IndexWriter writer = new IndexWriter(directory,config);

        Document document = new Document();
        document.add(new StringField("ticketId",String.valueOf(ticketId), Field.Store.YES));
        document.add(new StringField("userId",userId,Field.Store.YES));
        document.add(new StringField("storedName",storedName,Field.Store.YES));
        document.add(new TextField("fileName",originalName,Field.Store.YES));
        document.add(new StoredField("filePath", fullPath));
        document.add(new TextField("content",fileText,Field.Store.YES));
        writer.addDocument(document);
//        writer.commit();
        writer.close();
    }

}
