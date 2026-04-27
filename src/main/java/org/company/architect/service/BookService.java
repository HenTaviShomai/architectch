package org.company.architect.service;


import org.company.architect.entity.Book;
import org.company.architect.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 图书业务层（Service），封装图书相关业务逻辑
 * 依赖Repository层完成数据持久化，不直接操作数据库
 */
@Service // 标识为Spring服务组件，纳入IoC容器管理
public class BookService {

    // 注入Repository层（构造函数注入，推荐方式，避免空指针）
    private final BookRepository bookRepository;

    @Autowired // 自动注入BookRepository（SpringBoot 4.3+可省略，仅需构造函数）
    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    /**
     * 查询所有图书
     * @return 图书列表
     */
    public List<Book> findAllBooks() {
        List<Book> bookList = bookRepository.findAll();
        System.out.println("【Service】查询到的图书总数：" + bookList.size());
        // 可选：打印每本图书的详细信息
        for (Book book : bookList) {
            System.out.println("【Service】图书信息：" + book);
        }
        List<Book> books = bookRepository.findAll();
        return books == null ? List.of() : books;
    }

    /**
     * 根据ID查询单个图书
     * @param id 图书ID
     * @return 对应图书对象（若不存在则抛异常）
     */
    public Book findBookById(Integer id) {
        Optional<Book> book = bookRepository.findById(id);
        return book.orElse(null); // 无数据返回null（修改页面需处理）
    }

    /**
     * 新增图书（无id）或修改图书（有id）
     * JPA的save方法会自动判断：id为空则新增，id存在则修改
     * @param book 图书对象
     * @return 保存/修改后的图书对象（含自增id）
     */
    public Book saveBook(Book book) {
        // 可在此添加业务逻辑：如价格校验、字段非空校验等
        // 示例：校验标题和作者非空（前端已校验，后端二次校验更安全）
        if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
            throw new RuntimeException("图书标题不能为空");
        }
        if (book.getAuthor() == null || book.getAuthor().trim().isEmpty()) {
            throw new RuntimeException("图书作者不能为空");
        }
        return bookRepository.save(book);
    }

    /**
     * 修改图书（复用save方法，需确保book含有效id）
     * @param book 含id的图书对象
     * @return 修改后的图书对象
     */
    public Book updateBook(Book book) {
        // 业务逻辑：修改前校验图书是否存在
        if (!bookRepository.existsById(book.getId())) {
            throw new RuntimeException("待修改的图书不存在，ID：" + book.getId());
        }
        // 调用save方法完成修改（id存在则更新）
        return bookRepository.save(book);
    }

    /**
     * 根据ID删除图书
     * @param id 图书ID
     */
    public void deleteBookById(Integer id) {
        // 业务逻辑：删除前校验图书是否存在
        if (!bookRepository.existsById(id)) {
            throw new RuntimeException("待删除的图书不存在，ID：" + id);
        }
        bookRepository.deleteById(id);
    }
}