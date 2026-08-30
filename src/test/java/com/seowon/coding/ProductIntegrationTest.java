package com.seowon.coding;

import com.seowon.coding.domain.mapper.ProductMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
public class ProductIntegrationTest {

    @Autowired
    ProductMapper productMapper;


    @Test
    void findByCategory() {
        //given

        //when

        //then


    }
}
