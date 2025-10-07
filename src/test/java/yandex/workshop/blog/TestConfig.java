package yandex.workshop.blog;

import static org.mockito.Mockito.mock;

import javax.sql.DataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.jdbc.repository.config.EnableJdbcRepositories;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import yandex.workshop.blog.repo.CommentRepository;
import yandex.workshop.blog.repo.PostRepository;
import yandex.workshop.blog.service.PostService;

@Configuration
@ComponentScan(basePackages = "yandex.workshop.blog")
//@EnableJdbcRepositories(basePackages = "yandex.workshop.blog.repo")
//@EnableTransactionManagement
@PropertySource("classpath:application-test.properties")
public class TestConfig {
//	@Bean
//	public DataSource dataSource() {
//		return new EmbeddedDatabaseBuilder()
//			.setType(EmbeddedDatabaseType.H2)
//			.addScript("classpath:schema.sql")
//			.build();
//	}
//
//	@Bean
//	public NamedParameterJdbcTemplate namedParameterJdbcTemplate(DataSource dataSource) {
//		return new NamedParameterJdbcTemplate(dataSource);
//	}
//
//	@Bean
//	public PlatformTransactionManager transactionManager(DataSource dataSource) {
//		return new DataSourceTransactionManager(dataSource);
//	}


	@Bean
	public PostRepository postRepository(){
		return mock(PostRepository.class);
	}

	@Bean
	public CommentRepository commentRepository(){
		return mock(CommentRepository.class);
	}

	@Bean
	public PostService postService(PostRepository postRepository,
								   CommentRepository commentRepository){
		return new PostService(postRepository, commentRepository);
	}

}
