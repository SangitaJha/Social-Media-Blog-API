package com.example.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.entity.Account;
import com.example.entity.Message;
import com.example.service.AccountService;
import com.example.service.MessageService;

@RestController
@RequestMapping
public class SocialMediaController {

    private AccountService accountService;
    private MessageService messageService;

    public SocialMediaController (AccountService accountService, MessageService messageService) {
        this.accountService= accountService;
        this.messageService = messageService;
    }

    //* ACCOUNT HANDLER *//

    @PostMapping("/register")
    public ResponseEntity<Account> register (@RequestBody Account account) {
        String username = account.getUsername();
        String password = account.getPassword();

        if (username.isBlank() || password.length() < 4) 
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(account);
        if (accountService.getByUsername(username) != null)
            return ResponseEntity.status(HttpStatus.CONFLICT).body(account);
        accountService.register(account);
        return ResponseEntity.ok(account);
    }

    @PostMapping("/login")
    public ResponseEntity<Account> login (@RequestBody Account account) {
        String username = account.getUsername();
        String password = account.getPassword();

        Account accountBody = accountService.login(username, password);
        if (accountBody != null) return ResponseEntity.ok(accountBody);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(account);
    }

    //* MESSAGES HANDLER *//

    @PostMapping("/messages")
    public ResponseEntity<Message> postMessage (@RequestBody Message message) {
        String new_text = message.getMessageText();
        
        int posted_by = message.getPostedBy();
        if (new_text.isBlank() || new_text.length() > 255 || accountService.getById(posted_by) == null) 
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(message);
        messageService.createMessage(message);
        return ResponseEntity.ok(message);
    }

    @GetMapping("/messages")
    public ResponseEntity<List<Message>> getAllMessages() {
        return ResponseEntity.ok(messageService.getAllMessages());
    }

    @GetMapping("/messages/{message_id}")
    public ResponseEntity<Message> getMessageById (@PathVariable int message_id) {
        return ResponseEntity.ok(messageService.getMessageById(message_id));
    }

    @DeleteMapping("/messages/{message_id}")
    public ResponseEntity<String> deleteMessageByIdHandler(@PathVariable int message_id) {
        Message message = messageService.getMessageById(message_id);

        if (message == null) {
            return ResponseEntity.ok("");
        }
        messageService.deleteMessageById(message_id);
        return ResponseEntity.ok("1");
    }

    @PatchMapping("/messages/{message_id}")
    public ResponseEntity<String> updateMessageTextHandler (@PathVariable int message_id, @RequestBody Message bodyMessage) {
        Message message = messageService.getMessageById(message_id);
        String new_text = bodyMessage.getMessageText();

        if (message == null || new_text.isBlank() || new_text.length() > 255) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("");
        }
        messageService.updateMessage(message_id, new_text);
        return ResponseEntity.ok("1");
    }
    
    @GetMapping("/accounts/{account_id}/messages")
    public ResponseEntity<List<Message>> getAllMessagesByAccountId(@PathVariable int account_id) {
        return ResponseEntity.ok(messageService.getMessagesByAccountId(account_id));
    }
}
