package com.qihong.common;


import com.qihong.utils.JsonUtils;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.TextField;
import org.apache.lucene.index.*;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.index.IndexableField;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.ScoreDoc;
import org.apache.lucene.search.TopDocs;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class LuceneTests {
    public static void main(String[] args) throws Exception {
        String indexDir = "C:\\myfile\\products";
        //创建索引
//        createIndex(indexDir);

        //中文搜索不出来
        String jsonDoc = "{\"songName\":\"hello world is chinese\",\"songer\":\"liudehua hk\",\"lyrics\":\"lyricslyricslyricslyrics 2022\"}";
//        String jsonDoc = "{\"aaa\":\"111\"}";
        indexDoc(indexDir, jsonDoc, "chinese");

    }

    //创建索引
    private static void createIndex(String indexDir) throws Exception {
        //准备目录
        Directory dir = FSDirectory.open(Paths.get(indexDir));
        //准备分词器
        Analyzer analyzer = new StandardAnalyzer();
        //配置
        IndexWriterConfig iwConfig = new IndexWriterConfig(analyzer);

        //创建索引
        IndexWriter iw = new IndexWriter(dir, iwConfig);
        //关闭索引
        iw.close();
    }

    private static void indexDoc(String indexDir, String jsonDoc, String queryStr) throws Exception {
        //准备目录
        Directory dir = FSDirectory.open(Paths.get(indexDir));
        //准备分词器
        Analyzer analyzer = new StandardAnalyzer();
        //配置
        IndexWriterConfig iwConfig = new IndexWriterConfig(analyzer);
        //创建索引
        IndexWriter iw = new IndexWriter(dir, iwConfig);
        //json转document对象
        Document doc = Json2Doc(jsonDoc);
        iw.addDocument(doc);


        //IndexReader实例
        IndexReader ir = DirectoryReader.open(dir);
        IndexSearcher searcher = new IndexSearcher(ir);

        //查询索引
        QueryParser parser = new QueryParser("songName", analyzer);
        Query query = parser.parse(queryStr);

        TopDocs hits = searcher.search(query, 10);
        String result = "结果=";
        for (ScoreDoc scoreDoc : hits.scoreDocs) {
            //拿到文档
            Document rdoc = searcher.doc(scoreDoc.doc);
            List<IndexableField> fields = rdoc.getFields();
            for (IndexableField f : fields) {
                result += f.name() + ":" + f.stringValue() + ",\r\n";
            }
            System.out.println("result=" + result);
        }
        System.out.println("总的查询结果result=" + result);
        ir.close();

        //关闭索引
        iw.close();
    }

    /**
     * 输出结果
     * 总的查询结果result=结果=songName:hello world is chinese,
     * lyrics:lyricslyricslyricslyrics 2022,
     * songer:liudehua hk,
     */

    private static Document Json2Doc(String jsonDoc) {
        Document doc = new Document();
        Map parse = JsonUtils.parse(jsonDoc, Map.class);

        Set<String> keys = parse.keySet();
        for (String key : keys) {
            doc.add(new TextField(key, (String) parse.get(key), Field.Store.YES));
        }
        return doc;
    }


}
