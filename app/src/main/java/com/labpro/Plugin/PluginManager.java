package com.labpro.Plugin;
import java.io.File;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Map;
import java.util.HashMap;
import java.util.Collection;
import java.util.Enumeration;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class PluginManager {
    //TODO: Load last loaded plugins in a persistent way

    
    private final Map<String, IPlugin> plugins = new HashMap<>();

    public void loadPlugin(String jarPath) throws Exception {
        File jarFile = new File(jarPath);
        if (!jarFile.exists() || !jarFile.getName().endsWith(".jar")) {
            throw new IllegalArgumentException("Invalid JAR path: " + jarPath);
        }

        URL jarURL = jarFile.toURI().toURL();
        try (URLClassLoader loader = new URLClassLoader(new URL[]{jarURL}, this.getClass().getClassLoader());
            JarFile jar = new JarFile(jarFile)) {

            Enumeration<JarEntry> entries = jar.entries();

            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();

                if (entry.isDirectory() || !entry.getName().endsWith(".class")) continue;

                // Convert entry name to class name
                String className = entry.getName()
                    .replace('/', '.')
                    .replace(".class", "");

                try {
                    Class<?> clazz = Class.forName(className, true, loader);

                    // Check if it implements IPlugin and is not abstract
                    if (IPlugin.class.isAssignableFrom(clazz) &&
                        !Modifier.isAbstract(clazz.getModifiers()) &&
                        !clazz.isInterface()) {

                        IPlugin plugin = (IPlugin) clazz.getDeclaredConstructor().newInstance();
                        plugins.put(plugin.getName(), plugin);
                        System.out.println("Loaded plugin: " + plugin.getName());
                    }
                } catch (ClassNotFoundException | NoClassDefFoundError ignored) {
                    // Ignore classes that can't be loaded or are invalid
                }
            }
        }
    }

    public IPlugin getPlugin(String name) {
        return plugins.get(name);
    }

    public Collection<IPlugin> getAllPlugins() {
        return plugins.values();
    }
    public void executePlugin(String name) {
        IPlugin plugin = getPlugin(name);
        if (plugin != null) {
            plugin.execute();
        } else {
            System.out.println("Plugin not found: " + name);
        }
    }
}
