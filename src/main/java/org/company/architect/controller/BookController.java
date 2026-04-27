package org.company.architect.controller;


import org.company.architect.entity.Book;
import org.company.architect.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 图书控制器（Controller），负责接收前端请求、调用Service层、跳转Thymeleaf视图
 * 所有请求路径统一以/book开头，区分不同业务操作
 */
@Controller
// 统一前缀，简化路径配置
public class BookController {

    // 注入Service层，通过构造函数注入（推荐）
    private final BookService bookService;

    @Autowired
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }


    @GetMapping({"/", "/index"})
    public String index(Model model) {
        // ====== 1. 请求触发时立即打印 ======
        System.out.println("【后端】接收到首页请求（获取bookList），时间：" + new Date());

        // 2. 查询bookList
        List<Book> bookList = bookService.findAllBooks();

        // ====== 3. 打印数据，验证传递给前端的内容 ======
        System.out.println("【后端】准备传递给index.html的bookList：");
        System.out.println("   - 数据条数：" + bookList.size());
        System.out.println("   - 数据内容：" + bookList);

        // 4. 传递数据给前端
        model.addAttribute("bookList", bookList);
        return "index";
    }


    @GetMapping("/toAdd")
    public String toAdd() {
        return "add"; // 跳转至templates/add.html
    }


    @PostMapping("/add")
    public String addBook(@ModelAttribute Book book) {
        // 调用Service完成新增
        bookService.saveBook(book);
        // 重定向至首页（根路径），刷新图书列表
        return "redirect:/";
    }


    @GetMapping("/toUpdate/{id}")
    public String toUpdate(@PathVariable Integer id, Model model) {
        // 调用Service查询单个图书，存入Model
        model.addAttribute("book", bookService.findBookById(id));
        return "update"; // 跳转至templates/update.html
    }


    @PostMapping("/update")
    public String updateBook(@ModelAttribute Book book) {
        // 调用Service完成修改
        bookService.updateBook(book);
        // 重定向至首页，展示修改后的数据
        return "redirect:/";
    }


    @GetMapping("/delete/{id}")
    public String deleteBook(@PathVariable Integer id) {
        // 调用Service完成删除
        bookService.deleteBookById(id);
        // 重定向至首页，刷新图书列表
        return "redirect:/";
    }


    @GetMapping("/")
    public String rootIndex(Model model) {
        return index(model); // 复用首页逻辑
    }
}