package com.example.application_service.dao;

import com.example.application_service.dto.request.UserRequestDto;
import com.example.application_service.entity.Application;
import com.example.application_service.entity.User;
import com.example.application_service.service.RoleService;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class UserDao extends BaseHibernateDao<User, Integer> {

    private static final String FIND_BY_USERNAME_QUERY = "from User u join fetch u.roles where u.username=:username";
    private static final String FIND_ALL_USERS_QUERY = "from User u join fetch u.roles distinct ";
    private static final String FIND_BY_PASSPORT_SERIES_QUERY = "from User where passportSeries=:passportSeries";
    private static final String FIND_BY_PASSPORT_NUMBER_QUERY = "from User where passportNumber=:passportNumber";
    private static final String FIND_BY_FULL_PASSPORT_QUERY =
            "from User where passportSeries=:passportSeries and passportNumber=:passportNumber";
    private static final String FIND_BY_NAME_QUERY = "from User where firstname=:firstname and surname=:surname";
    private static final String FIND_BY_PHONE_QUERY = "from User where phoneNumber=:phoneNumber";

    private static final String FIELD_FIRSTNAME = "firstname";
    private static final String FIELD_SURNAME = "surname";
    private static final String FIELD_PATRONYMIC = "patronymic";
    private static final String FIELD_BIRTHDAY = "birthday";
    private static final String FIELD_PASSPORT_SERIES = "passportSeries";
    private static final String FIELD_PASSPORT_NUMBER = "passportNumber";
    private static final String FIELD_ADDRESS = "address";
    private static final String FIELD_PHONE_NUMBER = "phoneNumber";
    private static final String FIELD_MARITAL_STATUS = "maritalStatus";
    private static final String FIELD_USERNAME = "username";
    private static final int UNSET_PASSPORT_VALUE = 0;

    private final RoleService roleService;

    @Autowired
    public UserDao(SessionFactory sessionFactory, RoleService roleService) {
        super(sessionFactory, User.class);
        this.roleService = roleService;
    }

    public void giveRoot(int userId) {
        User user = getUserById(userId);
        user.setRole(roleService.getAdmin());
    }

    public void addUser(User user) {
        save(user);
    }

    public User getUserByUsername(String username) {
        return currentSession()
                .createQuery(FIND_BY_USERNAME_QUERY, User.class)
                .setParameter(FIELD_USERNAME, username)
                .getSingleResultOrNull();
    }

    public List<User> getUserByFilters(UserRequestDto filter, int limit, int offset) {
        Session session = currentSession();
        CriteriaBuilder criteriaBuilder = session.getCriteriaBuilder();
        CriteriaQuery<User> criteriaQuery = criteriaBuilder.createQuery(User.class);
        Root<User> root = criteriaQuery.from(User.class);

        FilterContext context = new FilterContext(criteriaBuilder, root, new ArrayList<>());
        collectFilterPredicates(context, filter);
        criteriaQuery.where(criteriaBuilder.and(context.predicates().toArray(Predicate[]::new)));
        criteriaQuery.orderBy(criteriaBuilder.asc(root.get("id")));

        return session.createQuery(criteriaQuery)
                .setFirstResult(offset)
                .setMaxResults(limit)
                .getResultList();
    }

    public List<User> getAllUsers() {
        return currentSession()
                .createQuery(FIND_ALL_USERS_QUERY, User.class)
                .getResultList();
    }

    public User getUserById(int userId) {
        return findById(userId).orElse(null);
    }

    public User getUserByPassportSeries(int passportSeries) {
        return currentSession()
                .createQuery(FIND_BY_PASSPORT_SERIES_QUERY, User.class)
                .setParameter(FIELD_PASSPORT_SERIES, passportSeries)
                .getSingleResultOrNull();
    }

    public User getUserByPassportNumber(int passportNumber) {
        return currentSession()
                .createQuery(FIND_BY_PASSPORT_NUMBER_QUERY, User.class)
                .setParameter(FIELD_PASSPORT_NUMBER, passportNumber)
                .getSingleResultOrNull();
    }

    public User getUserByFullPassport(int passportSeries, int passportNumber) {
        return currentSession()
                .createQuery(FIND_BY_FULL_PASSPORT_QUERY, User.class)
                .setParameter(FIELD_PASSPORT_SERIES, passportSeries)
                .setParameter(FIELD_PASSPORT_NUMBER, passportNumber)
                .getSingleResultOrNull();
    }

    public List<User> getUsersByName(String firstName, String surname) {
        return currentSession()
                .createQuery(FIND_BY_NAME_QUERY, User.class)
                .setParameter(FIELD_FIRSTNAME, firstName)
                .setParameter(FIELD_SURNAME, surname)
                .getResultList();
    }

    public User getUsersByPhone(String phone) {
        return currentSession()
                .createQuery(FIND_BY_PHONE_QUERY, User.class)
                .setParameter(FIELD_PHONE_NUMBER, phone)
                .getSingleResultOrNull();
    }

    public List<Application> getUsersApplications(int userId) {
        User user = getUserById(userId);
        return user.getApplications();
    }

    private void collectFilterPredicates(FilterContext context, UserRequestDto filter) {
        context.addIfText(FIELD_FIRSTNAME, filter.firstname);
        context.addIfText(FIELD_SURNAME, filter.surname);
        context.addIfText(FIELD_PATRONYMIC, filter.patronymic);
        context.addIfText(FIELD_ADDRESS, filter.address);
        context.addIfText(FIELD_PHONE_NUMBER, filter.phoneNumber);
        context.addIfPresent(FIELD_BIRTHDAY, filter.birthday);
        context.addIfPresent(FIELD_MARITAL_STATUS, filter.maritalStatus);
        context.addIfNonZero(FIELD_PASSPORT_SERIES, filter.passportSeries);
        context.addIfNonZero(FIELD_PASSPORT_NUMBER, filter.passportNumber);
    }

    private record FilterContext(CriteriaBuilder criteriaBuilder, Root<User> root, List<Predicate> predicates) {

        private void addIfText(String fieldName, String value) {
            if (value != null && !value.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get(fieldName), value));
            }
        }

        private void addIfPresent(String fieldName, Object value) {
            if (value != null) {
                predicates.add(criteriaBuilder.equal(root.get(fieldName), value));
            }
        }

        private void addIfNonZero(String fieldName, int value) {
            if (value != UNSET_PASSPORT_VALUE) {
                predicates.add(criteriaBuilder.equal(root.get(fieldName), value));
            }
        }
    }
}
