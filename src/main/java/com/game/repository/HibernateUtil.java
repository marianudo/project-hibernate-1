package com.game.repository;

import java.util.function.Consumer;
import java.util.function.Function;

import com.game.entity.Player;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

@SuppressWarnings("resource")
public class HibernateUtil {
  private static SessionFactory sessionFactory;

  private static Configuration configuration(Class<?>... entities) {
    Configuration configuration = new Configuration();
    for (Class<?> entity : entities) {
      configuration.addAnnotatedClass(entity);
    }
    configuration.setProperty("hibernate.dialect", "org.hibernate.dialect.MySQL8Dialect");
    configuration.setProperty("hibernate.connection.driver_class", "com.mysql.cj.jdbc.Driver");
    configuration.setProperty("hibernate.connection.url", "jdbc:mysql://localhost:3306/rpg");
    configuration.setProperty(
        "hibernate.connection.username",
        "root"); // TODO Change this to match your MySQL installation
    configuration.setProperty(
        "hibernate.connection.password",
        "root"); // TODO Change this to match your MySQL installation
    configuration.setProperty("hibernate.hbm2ddl.auto", "update");
    configuration.setProperty("hibernate.show_sql", "true");
    configuration.setProperty("hibernate.format_sql", "true");

    return configuration;
  }

  public static SessionFactory sessionFactory() {
    if (sessionFactory == null) {
      synchronized (HibernateUtil.class) {
        if (sessionFactory == null) {
          Configuration conf = configuration(Player.class);
          sessionFactory = conf.buildSessionFactory();
        }
      }
    }

    return sessionFactory;
  }

  public static void runInTransaction(Consumer<Session> sessionConsumer) {
    Function<Session, Void> fx =
        (session) -> {
          sessionConsumer.accept(session);
          return null;
        };

    runInTransactionAndGet(fx);
  }

  public static <T> T runInTransactionAndGet(Function<Session, T> fx) {
    Session session = sessionFactory().openSession();
    Transaction transaction = session.beginTransaction();
    T result = fx.apply(session);
    transaction.commit();
    session.close();
    return result;
  }
}
