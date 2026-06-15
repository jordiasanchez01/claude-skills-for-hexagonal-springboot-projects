package com.laberit.archetype.ports.driving.command;

import java.math.BigDecimal;

public record UpdateIngredientCommand(Long id, String name, String type, BigDecimal cost, Integer calories) {}
