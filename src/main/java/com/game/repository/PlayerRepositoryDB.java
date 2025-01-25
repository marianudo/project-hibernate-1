package com.game.repository;

import com.game.entity.Player;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.annotation.PreDestroy;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

@Repository(value = "db")
public class PlayerRepositoryDB implements IPlayerRepository {


    private final SessionFactory sessionFactory;

    @Autowired
    public PlayerRepositoryDB(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
        // MENTOR: I think we should create the session factory here using Properties, as stated in the assignment:
        /*
        QUOTE
        PlayerRepositoryDBAdd a private final field in the class SessionFactory sessionFactory,
        initialize this field in the class constructor. Use properties as in normal tasks (we will work with the MySQL database version 8). From interesting - add
properties.put(Environment.HBM2DDL_AUTO, "update");
This will allow you not to create a table manually (or through the execution of a sql script).
         */
        // As far as I understand, the constructor shouldn't get the SessionFactory by parameter.
        // Instead, it should initialize it.
    }

    @Override
    public List<Player> getAll(int pageNumber, int pageSize) {
        try (Session session = sessionFactory.openSession()) {
            // MENTOR: Depending on the database, we might need to also begin a transaction when reading the database.
            // Only needed if this code doesn't work and throws an exception saying that there is no current transaction.
            String nativeQuery = "SELECT * FROM player LIMIT :pageSize OFFSET :offset";
            return session.createNativeQuery(nativeQuery, Player.class)
                    .setParameter("pageSize", pageSize)
                    .setParameter("offset", pageNumber * pageSize)
                    .getResultList();

        }
    }

    @Override
    public int getAllCount() {
        try(Session session = sessionFactory.openSession()) {
            Query<Long> query = session.createNamedQuery("Player.countAll", Long.class);
            return query.getSingleResult().intValue();

        }
    }

    @Override
    public Player save(Player player) {
        // MENTOR The comment here applies to the rest of the code that makes updates in the database
        // We need to make sure that we manually rollback the transaction if an error occurs.
        // See private method fixedSave down below for reference.
        /*
            What might happen if we don't do this?
            1. Database inconsistencies: If an exception occurs while saving the `Player` object,
              the transaction will be left in an inconsistent state.
              Some changes might have been committed, while others might not have. This can lead to data corruption
              and inconsistencies in the database.
            2. Locks and deadlocks: If a transaction is left open due to an unhandled exception,
              it can hold locks on database resources. This can cause other transactions to wait or even lead to
              deadlocks, which can bring the entire application to a halt.
            3. Resource leaks: If the session is not properly closed, it can lead to resource leaks,
              such as open connections, locks, or cached data. This can cause performance issues, memory leaks,
              or even crashes.
            4. Data loss or corruption: In some cases, if an exception occurs during a transaction,
              data might be partially written or corrupted. Without a rollback, this corrupted data can be
              committed to the database, leading to data loss or corruption.
            5. Application instability: Unhandled exceptions can cause the application to become unstable,
              leading to unexpected behavior, errors, or crashes.
       */
        try(Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            session.save(player);
            session.getTransaction().commit();
            return player;

        }
    }

    private Player fixedSave(Player player) {
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            try {
                session.save(player);
                session.getTransaction().commit();
                return player;
            } catch (Exception e) {
                session.getTransaction().rollback();
                throw e; // re-throw (or wrap) the exception
            }
        } catch (Exception e) {
            // handle the exception that occurs while opening the session
            throw e; // re-throw (or wrap) the exception
        }
    }

    // ALSO MENTOR
    // As this code structure will be duplicated in all the methods that make updates in the database,
    // we should move it to a separate method, like this:
    private void updateOperation(Consumer<Session> logic) {
        try(Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            try {
                logic.accept(session);
                session.getTransaction().commit();
            } catch (Exception e) {
                session.getTransaction().rollback();
                throw e; // re-throw (or wrap) the exception
            }
        } catch (Exception e) {
            // handle the exception that occurs while opening the session
            throw e; // re-throw (or wrap) the exception
        }
    }

    // MENTOR The save method would then look like this:
    private Player fixedSaveSuggestedImplementation(Player player) {
        updateOperation(session -> session.save(player));
        return player;
    }
    // The same approach then can be used for the other methods.

    @Override
    public Player update(Player player) {
        try(Session session=sessionFactory.openSession()) {
            session.beginTransaction();
            session.update(player);
            session.getTransaction().commit();
            return player;

        }
    }

    @Override
    public Optional<Player> findById(long id) {

        try(Session session=sessionFactory.openSession()) {
            String nativeQuery = "SELECT * FROM player WHERE id = :id";
            return session.createNativeQuery(nativeQuery, Player.class)
                    .setParameter("id", id)
                    .getResultStream()
                    .findFirst();

        }
    }

    @Override
    public void delete(Player player) {
        try(Session session=sessionFactory.openSession()) {
            session.beginTransaction();
            session.delete(player);
            session.getTransaction().commit();
        }

    }

    @PreDestroy
    public void beforeStop() {
         if(sessionFactory != null) sessionFactory.close(); //sessionFactory.close();
    }
}