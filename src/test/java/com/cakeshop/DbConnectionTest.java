package com.cakeshop;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import com.cakeshop.entity.CakeType;
import com.cakeshop.mapper.CakeTypeMapper;
import java.sql.Connection;
import java.util.List;
import javax.sql.DataSource;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

/**
 * Needs a running MySQL with sql/schema.sql + sql/seed.sql loaded and
 * src/main/resources/jdbc.properties created from jdbc.properties.example.
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration("classpath:spring/applicationContext.xml")
public class DbConnectionTest {

    @Autowired private DataSource dataSource;
    @Autowired private CakeTypeMapper cakeTypeMapper;

    @Test
    public void canConnect() throws Exception {
        try (Connection c = dataSource.getConnection()) {
            assertEquals(true, c.isValid(2));
        }
    }

    @Test
    public void mapperReadsSeedData() {
        List<CakeType> types = cakeTypeMapper.selectAll();
        assertFalse("cake_type is empty - did you run sql/seed.sql?", types.isEmpty());
    }
}
