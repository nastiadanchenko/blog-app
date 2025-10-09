package yandex.workshop.blog;

import static org.mockito.Mockito.mock;

import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.jdbc.repository.config.AbstractJdbcConfiguration;
import org.springframework.data.jdbc.repository.config.EnableJdbcRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.transaction.PlatformTransactionManager;
import yandex.workshop.blog.repo.CommentRepository;
import yandex.workshop.blog.repo.PostRepository;

@Configuration
@EnableJdbcRepositories(basePackages = "yandex.workshop.blog.repo")
@PropertySource("classpath:test-application.properties")
public class DatabaseConfigTest extends AbstractJdbcConfiguration {

	@Value("${spring.sql.init.schema-locations}")
	private String initSchema;

	@Value("${spring.datasource.url}")
	private String url;

	@Bean
	public DataSource dataSource() {
		return new EmbeddedDatabaseBuilder()
			.setType(EmbeddedDatabaseType.H2)
			.setName(url)
			.addScript(initSchema)
			.build();
	}

	@Bean
	JdbcTemplate jdbcTemplate(DataSource dataSource){
		return new JdbcTemplate(dataSource);
	}

	@Bean
	public NamedParameterJdbcTemplate namedParameterJdbcTemplate(DataSource dataSource) {
		return new NamedParameterJdbcTemplate(dataSource);
	}

	@Bean
	public PlatformTransactionManager transactionManager(DataSource dataSource) {
		return new DataSourceTransactionManager(dataSource);
	}


	@Bean
	public PostRepository postRepository(){
		return mock(PostRepository.class);
	}

	@Bean
	public CommentRepository commentRepository(){
		return mock(CommentRepository.class);
	}

}


