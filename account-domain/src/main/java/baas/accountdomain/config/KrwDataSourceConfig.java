package baas.accountdomain.config;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.orm.jpa.JpaProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.Database;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import jakarta.persistence.EntityManagerFactory;

@Configuration
@Primary
@EnableTransactionManagement
@EnableJpaRepositories(
	basePackages = {
		"baas.accountdomain.repository.krw",
		"baas.accountdomain.repository.common"
	},
	entityManagerFactoryRef = "krwEntityManagerFactory",
	transactionManagerRef = "krwTransactionManager"
)
public class KrwDataSourceConfig {

	@Autowired
	private JpaProperties jpaProperties;

	@Bean
	@ConfigurationProperties(prefix = "spring.datasource.krw")
	public DataSource krwDataSource() {
		return DataSourceBuilder.create().build();
	}

	@Bean
	public LocalContainerEntityManagerFactoryBean krwEntityManagerFactory() {
		LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
		em.setDataSource(krwDataSource());
		// 공통 엔티티와 KRW 전용 엔티티 패키지 모두 포함
		em.setPackagesToScan(
			"baas.accountdomain.entity.krw",    // KRW 전용
			"baas.accountdomain.entity.common",  // 공통 엔티티
			"baas.accountdomain.entity.policy",
			"baas.accountdomain.entity.product"
		);
		em.setPersistenceUnitName("krw");

		em.setPersistenceProviderClass(org.hibernate.jpa.HibernatePersistenceProvider.class);

		// JpaVendorAdapter 설정
		HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
		vendorAdapter.setDatabase(Database.MYSQL);
		vendorAdapter.setGenerateDdl(true);
		vendorAdapter.setShowSql(true);
		em.setJpaVendorAdapter(vendorAdapter);

		// JPA Properties
		Map<String, String> jpaProperties = new HashMap<>();
		jpaProperties.put("hibernate.hbm2ddl.auto", "update");
		jpaProperties.put("hibernate.dialect", "org.hibernate.dialect.MySQL8Dialect");
		jpaProperties.put("hibernate.show_sql", "true");
		jpaProperties.put("hibernate.format_sql", "true");
		jpaProperties.put("hibernate.jdbc.time_zone", "UTC");

		em.setJpaPropertyMap(jpaProperties);

		return em;
	}

	@Bean
	@Primary // Master가되는 Datasouce를 지정
	public PlatformTransactionManager krwTransactionManager() {
		JpaTransactionManager transactionManager = new JpaTransactionManager();
		transactionManager.setEntityManagerFactory(krwEntityManagerFactory().getObject());
		return transactionManager;
	}
}
