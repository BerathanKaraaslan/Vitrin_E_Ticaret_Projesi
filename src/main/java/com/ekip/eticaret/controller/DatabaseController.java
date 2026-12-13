package com.ekip.eticaret.controller;

import com.ekip.eticaret.service.DatabaseService;
import com.ekip.eticaret.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@Controller
@RequestMapping("/superadmin/database")
public class DatabaseController {
    private final DatabaseService database;
    private final UserService users;
    public DatabaseController(DatabaseService database, UserService users) {
        this.database = database;
        this.users = users;
    }

    @GetMapping
    public String database(@RequestParam(defaultValue = "users") String table,
                           @RequestParam(defaultValue = "1") int p, Model model) {
        model.addAttribute("database", database.info());
        model.addAttribute("preview", database.preview(table, p));
        model.addAttribute("columns", database.columns(table));
        model.addAttribute("page", "superadmin-database");
        return "superadmin/database";
    }

    @PostMapping("/backup")
    public void backup(HttpServletResponse response) throws IOException {
        users.requireSuperAdmin();
        String stamp = ZonedDateTime.now(ZoneId.of("Europe/Istanbul"))
            .format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        response.setContentType("application/zip");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
            .filename("vitrin-yedek-" + stamp + ".zip").build().toString());
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
        database.writeBackup(response.getOutputStream());
    }
}
