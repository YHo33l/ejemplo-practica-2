package com.mycompany.ejemplopractica2;

import java.io.*;
import java.util.Scanner;

public class Sistema {
    private Personaje[] personajes;
    private Batalla[] historialBatallas;
    private int cantPersonajes;
    private int cantBatallas;
    private int buscadorDeIdPersonajes;
    private int buscadorDeIdBatallas;
    
    public Sistema() {
        this.personajes = new Personaje[10]; // Tamaño inicial
        this.historialBatallas = new Batalla[10]; // Tamaño inicial
        this.cantPersonajes = 0;
        this.cantBatallas = 0;
        this.buscadorDeIdPersonajes = 1;
        this.buscadorDeIdBatallas = 1;
    }
    
    public boolean agregarPersonaje(String nombre, String arma, int hp, int ataque, int velocidad, int agilidad, int defensa) {
        Personaje personaje = new Personaje (buscadorDeIdPersonajes, nombre, arma , hp , ataque, velocidad, agilidad , defensa);
        personajes[cantPersonajes] = personaje;
        cantPersonajes++;
        buscadorDeIdPersonajes++;
        System.out.println("Personaje agregado");
        
        return true;
    }
    
    public boolean existePersonajePorNombre(String nombre) {
        for (int i = 0; i < cantPersonajes; i++) {
            if (personajes[i].getNombre().equalsIgnoreCase(nombre)) {
                return true;
            }
        }
        return false;
    }
    
    public Personaje buscarPersonajePorNombre(String nombre) {
        for (int i = 0; i < cantPersonajes; i++) {
            if (personajes[i].getNombre().equalsIgnoreCase(nombre)) {
                return personajes[i];
            }
        }
        return null;
    }
    
    public Personaje buscarPersonajePorId(int id) {
        for (int i = 0; i < cantPersonajes; i++) {
            if (personajes[i].getId() == id) {
                return personajes[i];
            }
        }
        return null;
    }
    
    public boolean modificarPersonaje(int id, String arma, int hp, int ataque, int velocidad, int agilidad, int defensa) {
        Personaje personaje = buscarPersonajePorId(id);
        
        if (personaje == null) {
            return false;
        }
        
        // Validar rangos
        if (hp < 100 || hp > 500 || 
            ataque < 10 || ataque > 100 || 
            velocidad < 1 || velocidad > 10 || 
            agilidad < 1 || agilidad > 10 || 
            defensa < 1 || defensa > 50) {
            return false;
        }
        
        personaje.setArma(arma);
        personaje.setHp(hp);
        personaje.setAtaque(ataque);
        personaje.setVelocidad(velocidad);
        personaje.setAgilidad(agilidad);
        personaje.setDefensa(defensa);
        
        return true;
    }
    
    public boolean eliminarPersonaje(int id) {
        
        Personaje personaje = buscarPersonajePorId(id);
        
        if(personaje == null){     
            return false;
        }
        
        for(int i = id; i < 10; i++){
            personajes[i-1].setNombre(personajes[i].getNombre());
            personajes[i-1].setArma(personajes[i].getArma());
            personajes[i-1].setHp(personajes[i].getHp());
            personajes[i-1].setAtaque(personajes[i].getAtaque());
            personajes[i-1].setVelocidad(personajes[i].getVelocidad());
            personajes[i-1].setAgilidad(personajes[i].getAgilidad());
            personajes[i-1].setDefensa(personajes[i].getDefensa());
        }
        
        personajes[9].setNombre("");
        personajes[9].setArma("");
        personajes[9].setHp(0);
        personajes[9].setAtaque(0);
        personajes[9].setVelocidad(0);
        personajes[9].setAgilidad(0);
        personajes[9].setDefensa(0);
        
        cantPersonajes--;
        buscadorDeIdPersonajes--;
        
        System.out.println("Se elimino un personaje");
        
        return true;
    }
    
    public Personaje[] getPersonajes() {
        Personaje[] resultado = new Personaje[cantPersonajes];
        for (int i = 0; i < cantPersonajes; i++) {
            resultado[i] = personajes[i];
        }
        return resultado;
    }
    
    public Batalla[] getHistorialBatallas() {
        Batalla[] resultado = new Batalla[cantBatallas];
        for(int i = 0; i < cantBatallas; i++){
            resultado[i] = historialBatallas[i];
        }
        return resultado;
    }
    
    public void simularBatalla(Personaje personaje1, Personaje personaje2) throws InterruptedException {
        Batalla batalla = new Batalla(buscadorDeIdBatallas,personaje1.getNombre(),personaje2.getNombre());
        PersonajeBatalla personajeBatalla = new PersonajeBatalla(personaje1,personaje2,batalla);
        System.out.println(personajeBatalla);
        historialBatallas[cantBatallas]=batalla;
        cantBatallas++;
        buscadorDeIdBatallas++;
        
    }
    
    public boolean guardarEstado(String archivo) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(archivo))) {
            oos.writeInt(cantPersonajes);
            for (int i = 0; i < cantPersonajes; i++) {
                oos.writeObject(personajes[i]);
            }
            
            oos.writeInt(cantBatallas);
            for (int i = 0; i < cantBatallas; i++) {
                oos.writeObject(historialBatallas[i]);
            }
            
            oos.writeInt(buscadorDeIdPersonajes);
            oos.writeInt(buscadorDeIdBatallas);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean cargarEstado(String archivo) {
    try {
        // Obtener la ruta del directorio actual de trabajo
        String directorioActual = System.getProperty("user.dir");
        File file = new File(directorioActual, archivo);
        
        System.out.println("Buscando archivo en: " + file.getAbsolutePath());
        
        ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file));
        
        cantPersonajes = ois.readInt();
        personajes = new Personaje[Math.max(10, cantPersonajes * 2)];
        for (int i = 0; i < cantPersonajes; i++) {
            personajes[i] = (Personaje) ois.readObject();
        }
        
        cantBatallas = ois.readInt();
        historialBatallas = new Batalla[Math.max(10, cantBatallas * 2)];
        for (int i = 0; i < cantBatallas; i++) {
            historialBatallas[i] = (Batalla) ois.readObject();
        }
        
        buscadorDeIdPersonajes = ois.readInt();
        buscadorDeIdBatallas = ois.readInt();
        
        ois.close();
        return true;
    } catch (IOException | ClassNotFoundException e) {
        System.out.println("Error al cargar el archivo: " + e.getMessage());
        e.printStackTrace();
        return false;
    }
}
    
    public void guardarEstadoTexto(String archivo) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(archivo))) {
            // Guardar personajes
            writer.println("===== PERSONAJES =====");
            for (int i = 0; i < cantPersonajes; i++) {
                Personaje p = personajes[i];
                writer.println(p.getId() + "|" + p.getNombre() + "|" + p.getArma() + "|" + 
                              p.getHp() + "|" + p.getAtaque() + "|" + p.getVelocidad() + "|" + 
                              p.getAgilidad() + "|" + p.getDefensa() + "|" + 
                              p.getBatallasGanadas() + "|" + p.getBatallasPerdidas());
            }
            
            // Guardar batallas
            writer.println("===== BATALLAS =====");
            for (int i = 0; i < cantBatallas; i++) {
                Batalla b = historialBatallas[i];
                writer.println(b.getId() + "|" + b.getFechaHora().getTime() + "|" + 
                              b.getPersonaje1() + "|" + b.getPersonaje2() + "|" + 
                              (b.getGanador() != null ? b.getGanador() : ""));
                
                // Guardar bitácora de la batalla
                writer.println("--- BITACORA ---");
                EventoBatalla[] eventos = b.getBitacora();
                for (EventoBatalla evento : eventos) {
                    writer.println(evento.getDescripcion());
                }
                writer.println("--- FIN BITACORA ---");
            }
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public int getNumPersonajes() {
        return cantPersonajes;
    }

    public void setNumPersonajes(int numPersonajes) {
        this.cantPersonajes = numPersonajes;
    }

    public void setPersonajes(Personaje[] personajes) {
        this.personajes = personajes;
    }
  
}