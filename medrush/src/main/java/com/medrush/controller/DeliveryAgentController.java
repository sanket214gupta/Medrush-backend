package com.medrush.controller;

import com.medrush.entity.DeliveryAgent;
import com.medrush.repository.DeliveryAgentRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/agents")
public class DeliveryAgentController {

    private final DeliveryAgentRepository agentRepository;

    public DeliveryAgentController(DeliveryAgentRepository agentRepository) {
        this.agentRepository = agentRepository;
    }

    // ✅ CREATE AGENT
    @PostMapping
    public DeliveryAgent createAgent(@RequestBody DeliveryAgent agent) {
        return agentRepository.save(agent);
    }

    // ✅ GET ALL AGENTS
    @GetMapping
    public List<DeliveryAgent> getAllAgents() {
        return agentRepository.findAll();
    }
}