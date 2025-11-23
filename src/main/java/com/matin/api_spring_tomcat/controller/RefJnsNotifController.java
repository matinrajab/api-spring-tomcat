package com.matin.api_spring_tomcat.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.matin.api_spring_tomcat.model.RefJnsNotif;
import com.matin.api_spring_tomcat.service.RefJnsNotifService;

@RestController
@RequestMapping("/ref-jns-notif")
public class RefJnsNotifController {
	private final RefJnsNotifService service;
	
	public RefJnsNotifController(RefJnsNotifService service) {
		this.service = service;
	}
	
	@GetMapping
	public List<RefJnsNotif> getAll(){
		return service.getAll();
	}
	
	@PostMapping
	public void add(@RequestBody RefJnsNotif ref) {
		service.add(ref);
	}
	
	@PutMapping("/{id}")
	public void update(@PathVariable Long id, @RequestBody RefJnsNotif ref) {
		service.update(id, ref);
	}
	
	@DeleteMapping("/{id}")
	public void delete(@PathVariable Long id) {
		service.delete(id);
	}
}
