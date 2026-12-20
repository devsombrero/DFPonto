package br.com.devsombrero.dfponto.srv.trabalhador.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import br.com.devsombrero.dfponto.srv.trabalhador.adapter.outbound.persistence.entity.ColaboradorEntity;
import br.com.devsombrero.dfponto.srv.trabalhador.adapter.outbound.persistence.gateway.ColaboradorGatewayImpl;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.core.convert.DefaultDbRefResolver;
import org.springframework.data.mongodb.core.convert.DefaultMongoTypeMapper;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;

@Configuration
@EnableMongoAuditing
public class MongoConfig {

    @Bean
    public ApplicationRunner indiceUnicoCpfColaborador(MongoTemplate mongoTemplate) {
        return args -> mongoTemplate.indexOps(ColaboradorEntity.class).createIndex(
                new Index()
                        .on(ColaboradorGatewayImpl.CAMPO_CPF, Sort.Direction.ASC)
                        .unique()
                        .named("uk_colaborador_cpf")
        );
    }

    @Bean
    public MappingMongoConverter mappingMongoConverter(
            MongoDatabaseFactory databaseFactory,
            MongoMappingContext context
    ) {
        DefaultDbRefResolver dbRefResolver = new DefaultDbRefResolver(databaseFactory);
        MappingMongoConverter converter = new MappingMongoConverter(dbRefResolver, context);

        converter.setTypeMapper(new DefaultMongoTypeMapper(null));
        return converter;
    }
}
