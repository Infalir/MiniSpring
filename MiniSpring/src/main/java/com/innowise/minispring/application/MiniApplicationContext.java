package com.innowise.minispring.application;

import com.innowise.minispring.annotations.*;
import com.innowise.minispring.interfaces.*;
import java.io.File;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.*;
public class MiniApplicationContext {
    private final Map<Class<?>, Object> allBeans = new HashMap<>();
    private final String basePackage;

    public MiniApplicationContext(String basePackage) {
        this.basePackage = basePackage;
        initializeContext();
    }

    private void initializeContext() {
        try {
            Set<Class<?>> componentClasses = scanPackage(basePackage);
            createBeans(componentClasses);
            injectDependencies();
            initializeBeans();
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize MiniApplicationContext", e);
        }
    }

    private Set<Class<?>> scanPackage(String basePackage) throws Exception {
        Set<Class<?>> classes = new HashSet<>();
        String path = basePackage.replace('.', '/');
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        URL resource = classLoader.getResource(path);

        if (resource == null) {
            throw new RuntimeException("Package " + basePackage + " not found");
        }

        File directory = new File(resource.getFile());
        if (directory.exists()) {
            scanDirectory(directory, basePackage, classes);
        }

        return classes;
    }

    private void scanDirectory(File directory, String packageName, Set<Class<?>> classes) throws ClassNotFoundException {
        File[] files = directory.listFiles();
        if (files == null) return;

        for (File file : files) {
            if (file.isDirectory()) {
                scanDirectory(file, packageName + "." + file.getName(), classes);
            } else if (file.getName().endsWith(".class")) {
                String className = packageName + '.' + file.getName().substring(0, file.getName().length() - 6);
                Class<?> class1 = Class.forName(className);
                if (class1.isAnnotationPresent(Component.class)) {
                    classes.add(class1);
                }
            }
        }
    }

    private void createBeans(Set<Class<?>> componentClasses) throws Exception {
        for (Class<?> class1 : componentClasses) {
            if (isSingleton(class1)) {
                Object instance = createInstance(class1);
                allBeans.put(class1, instance);
            }
        }
    }

    private void injectDependencies() throws Exception {
        for (Object bean : allBeans.values()) {
            injectDependencies(bean);
        }
    }

    private void injectDependencies(Object bean) throws Exception {
        Class<?> class1 = bean.getClass();
        Field[] fields = class1.getDeclaredFields();

        for (Field field : fields) {
            if (field.isAnnotationPresent(Autowired.class)) {
                field.setAccessible(true);
                Class<?> fieldType = field.getType();
                Object dependency = findBean(fieldType);
                if (dependency == null) {
                    throw new RuntimeException("No bean found for type: " + fieldType.getName());
                }

                field.set(bean, dependency);
            }
        }
    }

    private Object findBean(Class<?> type) {
        Object bean = allBeans.get(type);
        if (bean != null) {
            return bean;
        }

        for (Map.Entry<Class<?>, Object> entry : allBeans.entrySet()) {
            if (type.isAssignableFrom(entry.getKey())) {
                return entry.getValue();
            }
        }

        return null;
    }

    private void initializeBeans() throws Exception {
        for (Object bean : allBeans.values()) {
            if (bean instanceof InitializingBean) {
                ((InitializingBean) bean).afterPropertiesSet();
            }
        }
    }

    private Object createInstance(Class<?> class1) throws Exception {
        return class1.getDeclaredConstructor().newInstance();
    }

    private boolean isSingleton(Class<?> class1) {
        if (class1.isAnnotationPresent(Scope.class)) {
            Scope scope = class1.getAnnotation(Scope.class);
            return "singleton".equals(scope.value());
        }
        return true;
    }

    private <T> T createTypedInstance(Class<T> class1) throws Exception {
        return class1.getDeclaredConstructor().newInstance();
    }

    @SuppressWarnings("unchecked")
    public <T> T getBean(Class<T> type) {
        Object bean = allBeans.get(type);
        if (bean != null) {
            return (T) bean;
        }

        for (Map.Entry<Class<?>, Object> entry : allBeans.entrySet()) {
            if (type.isAssignableFrom(entry.getKey())) {
                return (T) entry.getValue();
            }
        }

        if (type.isAnnotationPresent(Component.class) && !isSingleton(type)) {
            try {
                T instance = createTypedInstance(type);
                injectDependencies(instance);
                if (instance instanceof InitializingBean) {
                    ((InitializingBean) instance).afterPropertiesSet();
                }
                return instance;
            } catch (Exception e) {
                throw new RuntimeException("Failed to create prototype bean: " + type.getName(), e);
            }
        }

        throw new RuntimeException("No bean found for type: " + type.getName());
    }

    public Map<Class<?>, Object> getAllBeans() {
        return Collections.unmodifiableMap(allBeans);
    }
}
