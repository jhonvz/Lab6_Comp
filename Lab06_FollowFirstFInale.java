import java.util.*;

public class Lab06_FollowFirst {
    private final Map<String, List<String>> gramatica;
    private final Map<String, Set<String>> primeros;
    private final Map<String, Set<String>> siguientes;

    public Lab06_FollowFirst(Map<String, List<String>> gramatica) {
        this.gramatica = gramatica;
        this.primeros = new HashMap<>();
        this.siguientes = new HashMap<>();
        calcularTodosLosPrimeros();
        calcularTodosLosSiguientes();
    }

    public Set<String> CalcularPRIMERO(String simbolo) {
        return primeros.getOrDefault(simbolo, new HashSet<>());
    }

    public Set<String> CalcularSIGUIENTE(String simbolo) {
        return siguientes.getOrDefault(simbolo, new HashSet<>());
    }

    private void calcularTodosLosPrimeros() {
        for (String simbolo : gramatica.keySet()) {
            primeros.put(simbolo, new HashSet<>());
        }
        for (String simbolo : gramatica.keySet()) {
            calcularPrimero(simbolo, new HashSet<>());
        }
    }

    private void calcularPrimero(String simbolo, Set<String> visitados) {
        if (visitados.contains(simbolo)) return;
        visitados.add(simbolo);

        for (String produccion : gramatica.get(simbolo)) {
            String[] simbolos = produccion.split(" ");
            for (String s : simbolos) {
                if (!Character.isUpperCase(s.charAt(0))) {
                    primeros.get(simbolo).add(s);
                    break;
                } else {
                    calcularPrimero(s, visitados);
                    primeros.get(simbolo).addAll(primeros.get(s));
                    if (!primeros.get(s).contains("ε")) {
                        break;
                    }
                }
            }
        }
    }

    private void calcularTodosLosSiguientes() {
        for (String simbolo : gramatica.keySet()) {
            siguientes.put(simbolo, new HashSet<>());
        }
        siguientes.get(gramatica.keySet().iterator().next()).add("$");
        for (int i = 0; i < gramatica.size(); i++) {
            for (String noTerminal : gramatica.keySet()) {
                calcularSiguiente(noTerminal);
            }
        }
    }

    private void calcularSiguiente(String simbolo) {
        for (Map.Entry<String, List<String>> regla : gramatica.entrySet()) {
            String noTerminal = regla.getKey();
            for (String produccion : regla.getValue()) {
                String[] simbolos = produccion.split(" ");
                for (int i = 0; i < simbolos.length; i++) {
                    if (simbolos[i].equals(simbolo)) {
                        if (i + 1 < simbolos.length) {
                            String siguienteSimbolo = simbolos[i + 1];
                            if (!Character.isUpperCase(siguienteSimbolo.charAt(0))) {
                                siguientes.get(simbolo).add(siguienteSimbolo);
                            } else {
                                siguientes.get(simbolo).addAll(primeros.get(siguienteSimbolo));
                                siguientes.get(simbolo).remove("ε");
                                if (primeros.get(siguienteSimbolo).contains("ε")) {
                                    siguientes.get(simbolo).addAll(siguientes.get(noTerminal));
                                }
                            }
                        } else {
                            siguientes.get(simbolo).addAll(siguientes.get(noTerminal));
                        }
                    }
                }
            }
        }
    }

    public static void main(String[] args) {
        Map<String, List<String>> gramatica = new HashMap<>();
        gramatica.put("E", Arrays.asList("T A"));
        gramatica.put("A", Arrays.asList("+ T A", "ε"));
        gramatica.put("T", Arrays.asList("F B"));
        gramatica.put("B", Arrays.asList("* F B", "ε"));
        gramatica.put("F", Arrays.asList("( E )", "i"));

        Lab06_FollowFirst analizador = new Lab06_FollowFirst(gramatica);

        System.out.println("FIRST(E) = " + analizador.CalcularPRIMERO("E"));
        System.out.println("FIRST(T) = " + analizador.CalcularPRIMERO("T"));
        System.out.println("FIRST(F) = " + analizador.CalcularPRIMERO("F"));

        System.out.println("FOLLOW(E) = " + analizador.CalcularSIGUIENTE("E"));
        System.out.println("FOLLOW(T) = " + analizador.CalcularSIGUIENTE("T"));
        System.out.println("FOLLOW(F) = " + analizador.CalcularSIGUIENTE("F"));
    }
}