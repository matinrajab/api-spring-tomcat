package com.matin.api_spring_tomcat.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Hello {
	@RequestMapping("/")
	public String great() {
		return "Hello world!";
	}

	@RequestMapping("/login")
	public String login() {
		return "Login page...";
	}

	@RequestMapping("/register")
	public String register() {
		return "Register page...";
	}
}
