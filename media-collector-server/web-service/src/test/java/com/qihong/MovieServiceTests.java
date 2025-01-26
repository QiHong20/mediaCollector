package com.qihong;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.ArrayUtils;
import com.qihong.model.entity.*;
import com.qihong.model.enums.MoviePreviewRoleEnum;
import com.qihong.model.enums.ResourceSourceTypeEnum;
import com.qihong.service.*;
import com.qihong.utils.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.lucene.analysis.cn.smart.SmartChineseAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.IntPoint;
import org.apache.lucene.document.StoredField;
import org.apache.lucene.document.TextField;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.index.IndexableField;
import org.apache.lucene.queryparser.classic.ParseException;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.ScoreDoc;
import org.apache.lucene.search.TopDocs;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.util.CollectionUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, classes = Application.class)
@ActiveProfiles("qihong")
@Slf4j
public class MovieServiceTests {

    @Autowired
    private IMovieService movieService;

    @Autowired
    private IMovieFileService movieFileService;

    @Autowired
    private IMovieActorService movieActorService;
    @Autowired
    private IMoviePreviewService moviePreviewService;
    @Autowired
    private ITagService tagService;
    @Autowired
    private IGenreService genreService;

    @Autowired
    private IResourceService resourceService;

    @Test
    public void generateNfoText() {
        String movieNfoText = movieService.generateNfoText(1520);
        log.info(movieNfoText);
    }

    @Test

    public void init() {
        List<Movie> list = movieService.list();
        int count = 0;
        for (Movie movie : list) {
            log.info("第{}个", count++);
            List<MoviePreview> moviePreviewList = moviePreviewService.selectByMovieIdAndRole(movie.getId(), MoviePreviewRoleEnum.PREVIEW);


            if (CollectionUtils.isEmpty(moviePreviewList)) {
                //预览图记录
                MoviePreview moviePreview = new MoviePreview();
                moviePreview.setMovieId(movie.getId());
                moviePreview.setRole(MoviePreviewRoleEnum.PREVIEW.getType());
                moviePreviewService.save(moviePreview);

                Resource resource = Resource.newResource(ResourceSourceTypeEnum.MOVIE_PREVIEW, moviePreview.getUuid(), null);
                resourceService.save(resource);
            }


        }
    }


    @Test
    public void replaceT() {
        List<MovieActor> list = movieActorService.list(new QueryWrapper<MovieActor>().like("role", "："));
        for (MovieActor movie : list) {
            movie.setRole(movie.getRole().replaceAll("：", ""));
            movieActorService.updateById(movie);

        }
    }

    @Test
    public void test() {
        List<Movie> list = movieService.list(new QueryWrapper<Movie>().eq("matched", 1));
        Set<String> set = new HashSet<>();
        for (Movie movie : list) {
            String[] split = StringUtils.split(movie.getVideoId(), "-");
            if (!ArrayUtils.isEmpty(split)) {
                set.add(split[0]);
            }
        }

        tagService.remove(new QueryWrapper<Tag>().in("tag", set.stream().toList()));
        genreService.remove(new QueryWrapper<Genre>().in("genre", set.stream().toList()));
        log.info(JsonUtils.toJson(set));
    }


//    @Test
//    public void initPreview() {
//        List<Movie> list = movieService.list();
//        int count = 0;
//        for (Movie movie : list) {
//            log.info("第{}个", count++);
//            try {
//                moviePreviewService.init(movie.getId(), PreviewTypeEnum.MOVIE);
//            } catch (Exception e) {
//                log.error("error is", e);
//            }
//        }
//    }

    @Test
    public void initPreview2() {
        List<Movie> list = movieService.list();
        int count = 0;
        for (Movie movie : list) {
            log.info("第{}个", count++);
            try {
                MoviePreview moviePreview = new MoviePreview();
                moviePreview.setMovieId(movie.getId());
                moviePreview.setRole(MoviePreviewRoleEnum.PREVIEW.getType());
                moviePreviewService.save(moviePreview);

                Resource resource = Resource.newResource(ResourceSourceTypeEnum.MOVIE_PREVIEW, moviePreview.getUuid(), null);
                resourceService.save(resource);
            } catch (Exception e) {
                log.error("error is", e);
            }
        }
    }


    @Test
    public void testLucene() throws Exception {
        String indexDir = "C:\\myfile\\movie";

//        createIndex(indexDir);
//        addDocument(indexDir);
        search(indexDir);
    }

    private void createIndex(String indexDir) throws IOException {
        if (new File(indexDir).exists()) {
            return;
        }
        //准备目录
        Directory dir = FSDirectory.open(Paths.get(indexDir));
        //准备分词器
        SmartChineseAnalyzer analyzer = new SmartChineseAnalyzer();
        //配置
        IndexWriterConfig iwConfig = new IndexWriterConfig(analyzer);

        //创建索引
        IndexWriter iw = new IndexWriter(dir, iwConfig);
        //关闭索引
        iw.close();
    }

    private void addDocument(String indexDir) throws IOException {
        //准备目录
        Directory dir = FSDirectory.open(Paths.get(indexDir));
        //准备分词器
        SmartChineseAnalyzer analyzer = new SmartChineseAnalyzer();
        //配置
        IndexWriterConfig iwConfig = new IndexWriterConfig(analyzer);
        //创建索引
        IndexWriter iw = new IndexWriter(dir, iwConfig);
        //json转document对象

        List<Movie> movieList = movieService.list(new QueryWrapper<Movie>().select("id", "title", "outline", "original_title"));
        for (Movie movie : movieList) {
            Document doc = movie2Doc(movie);
            iw.addDocument(doc);
        }
        iw.close();
    }

    private Document movie2Doc(Movie movie) {
        Document doc = new Document();
        doc.add(new IntPoint("id", movie.getId()));
        doc.add(new StoredField("id", movie.getId()));
        addTextField(doc, "title", movie.getTitle(), Field.Store.YES);
        addTextField(doc, "outline", movie.getOutline(), Field.Store.NO);
        addTextField(doc, "originalTitle", movie.getOriginalTitle(), Field.Store.NO);
        return doc;
    }

    private void addTextField(Document doc, String name, String v, Field.Store store) {
        if (StringUtils.isEmpty(v)) {
            return;
        }

        doc.add(new TextField(name, v, store));

    }


    private void search(String indexDir) throws IOException, ParseException {
        //准备目录
        Directory dir = FSDirectory.open(Paths.get(indexDir));
        //IndexReader实例
        IndexReader ir = DirectoryReader.open(dir);
        IndexSearcher searcher = new IndexSearcher(ir);
        //准备分词器
        SmartChineseAnalyzer analyzer = new SmartChineseAnalyzer();
        //查询索引
        QueryParser parser = new QueryParser("title", analyzer);
//        parser.setDefaultOperator(QueryParser.Operator.OR);

//        Query query = parser.parse("title:劇場版ポケットモンスター みんなの物語 OR outline:劇場版ポケットモンスター みんなの物語 OR originalTitle:劇場版ポケットモンスター みんなの物語   ");
        Query query = parser.parse("(title:母乳) OR (outline:母乳 ) OR (originalTitle:母乳 )   ");

        TopDocs hits = searcher.search(query, 100);
        String result = "结果=";
        for (ScoreDoc scoreDoc : hits.scoreDocs) {
            //拿到文档

            Document rdoc = searcher.doc(scoreDoc.doc);
            List<IndexableField> fields = rdoc.getFields();
            for (IndexableField f : fields) {
                result += f.name() + ":" + f.stringValue() + ",\r\n";
            }
        }
        System.out.println("总的查询结果result=" + result);
        ir.close();

    }
}
