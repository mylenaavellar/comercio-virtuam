package com.exemplo.comercio_virtuam.service;

import com.exemplo.comercio_virtuam.model.Produto;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class LojaService {
    
    private final Map<Integer, Produto> produtos = new HashMap<>();

}