package com.client.controller;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.client.model.Client;
import com.client.model.Clientdto;
import com.client.repository.ClientRepository;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/clients")
public class ClientController {
    
	
	@Autowired
	private ClientRepository clientrepo;
	
	@GetMapping({"","/"})
	public String getClient(Model model) {
		var clients=clientrepo.findAll(Sort.by(Sort.Direction.ASC,"id"));
		model.addAttribute("clientsdetail", clients);
		return "clients/index";
	}
	
	@GetMapping("/create")
	public String clientdto(Model model) {
		Clientdto cdto=new Clientdto();
		model.addAttribute("clientdto", cdto);
		return "clients/create";
	} 
	
	@PostMapping("/create")
	public String createclientdto(
			@Valid @ModelAttribute Clientdto clientdto,
			BindingResult result
			){
		 if(clientrepo.findByEmail(clientdto.getEmail())!=null) {
			 result.addError(
					  new FieldError("clientdto","email",clientdto.getEmail(),
							  false,null,null,"Email Alreadu Is Used")
		      );
		 }
		 if(result.hasErrors()) {
			 return "clients/create";
		 }
		 
		 Client client=new Client();
		 client.setFirstName(clientdto.getFirstName());
		 client.setLastName(clientdto.getLastName());
		 client.setEmail(clientdto.getEmail());
		 client.setPhone(clientdto.getPhone());
		 client.setStatus(clientdto.getStatus());
		 client.setCreatedAt(new Date());
		 
		 clientrepo.save(client);
		return "redirect:/clients";
	} 
	
	
	@GetMapping("/edit")
	public String editclient(Model model,@RequestParam int id) {
		
		    Client client=clientrepo.findById(id).orElse(null);
		    if(client==null) {
		    	return "redirect:/clients";
		    }
		    
		    Clientdto clientdto=new Clientdto();
		    clientdto.setFirstName(client.getFirstName());
		    clientdto.setLastName(client.getLastName());
		    clientdto.setEmail(client.getEmail());
		    clientdto.setPhone(client.getPhone());
		    clientdto.setAddress(client.getAddress());
		    clientdto.setStatus(client.getStatus());
		    
		    model.addAttribute("client", client);
		    model.addAttribute("clientdto", clientdto);
		    
		    return "/clients/edit";
		    
	}
	
	@PostMapping("/edit")
	public String editclient(Model model,@RequestParam int id,
			@Valid @ModelAttribute Clientdto clientdto,
			BindingResult result) {
		
		Client  client=clientrepo.findById(id).orElse(null);
		if(client==null) {
			return "redirect:/clients";
		}
		
		model.addAttribute("client", client);
		
		if(result.hasErrors()) {
			return "/clients/edit";
		}
		
		client.setFirstName(clientdto.getFirstName());
		client.setLastName(clientdto.getLastName());
		client.setEmail(clientdto.getEmail());
		client.setPhone(clientdto.getPhone());
		client.setAddress(clientdto.getAddress());
		client.setStatus(clientdto.getStatus());
		
		try {
			clientrepo.save(client);
		}catch(Exception ex) {
			result.addError(
					  new FieldError("clientdto","email",clientdto.getEmail(),
							  false,null,null,"Email Alreadu Is Used")
		      );
			return "/clients/edit";
		}
		return "redirect:/clients";
	}
	
	@GetMapping("/delete")
	  public String deleteclient(int id) {
		
		Client client=clientrepo.findById(id).orElse(null);
		if(client!=null) {
			clientrepo.delete(client);
		}
		return "redirect:/clients";
	}
	
	
}
