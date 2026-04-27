package org.company.architect.repository;
import org.company.architect.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository // 标注为Repository组件，SpringBoot自动扫描并注入，更规范
public interface BookRepository extends JpaRepository<Book, Integer> {

}