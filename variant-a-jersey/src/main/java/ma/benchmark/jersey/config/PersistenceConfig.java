package ma.benchmark.jersey.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Gestion centralisée de l'EntityManagerFactory pour la variante Jersey.
 * 
 * Configuration via :
 * 1. persistence.xml (valeurs par défaut)
 * 2. Variables d'environnement (overrides optionnels)
 * 
 * Pattern Singleton thread-safe
 */
public final class PersistenceConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger(PersistenceConfig.class);
    private static final String PERSISTENCE_UNIT = "benchmarkPU";
    
    // Singleton instance (thread-safe avec initialization-on-demand)
    private static class Holder {
        static final PersistenceConfig INSTANCE = new PersistenceConfig();
    }

    private final EntityManagerFactory entityManagerFactory;

    private PersistenceConfig() {
        LOGGER.info("Initialisation de PersistenceConfig pour l'unité {}", PERSISTENCE_UNIT);
        
        // Charger uniquement les overrides depuis variables d'environnement
        Map<String, Object> overrides = loadEnvironmentOverrides();
        
        if (!overrides.isEmpty()) {
            LOGGER.info("Overrides détectés depuis variables d'environnement :");
            logConfiguration(overrides);
        } else {
            LOGGER.info("Utilisation de la configuration par défaut de persistence.xml");
        }
        
        this.entityManagerFactory = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT, overrides);
        
        // Validation de la connexion au démarrage
        validateConnection();
        
        // Hook de fermeture propre
        Runtime.getRuntime().addShutdownHook(new Thread(this::close));
        
        LOGGER.info("EntityManagerFactory initialisée avec succès");
    }

    /**
     * Récupère l'instance unique (thread-safe)
     */
    public static PersistenceConfig getInstance() {
        return Holder.INSTANCE;
    }

    /**
     * Crée un nouveau EntityManager
     * IMPORTANT : L'appelant doit le fermer après utilisation
     */
    public EntityManager createEntityManager() {
        return entityManagerFactory.createEntityManager();
    }

    /**
     * Fermeture propre de l'EntityManagerFactory
     */
    public void close() {
        if (entityManagerFactory != null && entityManagerFactory.isOpen()) {
            LOGGER.info("Fermeture de l'EntityManagerFactory");
            entityManagerFactory.close();
        }
    }

    /**
     * Valide la connexion JDBC au démarrage
     */
    public void validateConnection() {
        try (EntityManager em = createEntityManager()) {
            Object result = em.createNativeQuery("SELECT 1").getSingleResult();
            LOGGER.info("✓ Connexion JDBC validée avec succès (résultat: {})", result);
        } catch (Exception e) {
            LOGGER.error("✗ Échec de validation de la connexion JDBC", e);
            throw new RuntimeException("Impossible de se connecter à la base de données", e);
        }
    }

    /**
     * Charge les overrides depuis les variables d'environnement uniquement
     * Permet de modifier la config en production sans recompiler
     */
    private Map<String, Object> loadEnvironmentOverrides() {
        Map<String, Object> overrides = new HashMap<>();
        
        // JDBC (priorité maximale en production)
        overrideWithEnv(overrides, "jakarta.persistence.jdbc.url", "JDBC_URL");
        overrideWithEnv(overrides, "jakarta.persistence.jdbc.user", "JDBC_USER");
        overrideWithEnv(overrides, "jakarta.persistence.jdbc.password", "JDBC_PASSWORD");
        
        // HikariCP (pour ajuster le pool en fonction de la charge)
        overrideWithEnv(overrides, "hibernate.hikari.maximumPoolSize", "HIKARI_MAX_POOL_SIZE");
        overrideWithEnv(overrides, "hibernate.hikari.minimumIdle", "HIKARI_MIN_IDLE");
        
        // Mode debug (activer logs SQL si nécessaire)
        overrideWithEnv(overrides, "hibernate.show_sql", "SHOW_SQL");
        overrideWithEnv(overrides, "hibernate.format_sql", "FORMAT_SQL");
        
        return overrides;
    }

    /**
     * Override une propriété avec une variable d'environnement si présente
     */
    private void overrideWithEnv(Map<String, Object> target, String key, String envKey) {
        String value = System.getenv(envKey);
        if (value != null && !value.isBlank()) {
            target.put(key, value);
            LOGGER.debug("Override {} = {} (depuis ENV:{})", key, 
                key.toLowerCase().contains("password") ? "********" : value, 
                envKey);
        }
    }

    /**
     * Log la configuration finale (masque les mots de passe)
     */
    private void logConfiguration(Map<String, Object> config) {
        config.forEach((key, value) -> {
            String displayValue = key.toLowerCase().contains("password") 
                ? "********" 
                : String.valueOf(value);
            LOGGER.info("  {} = {}", key, displayValue);
        });
    }

    /**
     * Vérifie si l'EntityManagerFactory est ouverte
     */
    public boolean isOpen() {
        return entityManagerFactory != null && entityManagerFactory.isOpen();
    }

    /**
     * Récupère l'EntityManagerFactory (pour usage avancé uniquement)
     */
    public EntityManagerFactory getEntityManagerFactory() {
        return entityManagerFactory;
    }
}