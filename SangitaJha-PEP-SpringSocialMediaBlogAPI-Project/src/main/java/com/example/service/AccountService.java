package com.example.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.entity.Account;
import com.example.repository.AccountRepository;

@Service 
public class AccountService {
    AccountRepository accountRepository;
    @Autowired 
    public AccountService (AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public Account register(Account account) {
        return accountRepository.save(account);
    }

    public Account login(String username, String password) {
        Optional<Account> accountOptional = accountRepository.findByUsernameAndPassword(username, password);
        return accountOptional.orElse(null);
    }

    public Account getByUsername(String username) {
        Optional<Account> accountOptional = accountRepository.findByUsername(username);
        return accountOptional.orElse(null);
    }

    public Account getById(int accountId) {
        Optional<Account> accountOptional = accountRepository.findById(accountId);
        return accountOptional.orElse(null);
    }
}