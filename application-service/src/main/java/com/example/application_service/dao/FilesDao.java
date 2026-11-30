package com.example.application_service.dao;

import com.example.application_service.entity.File;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

@Repository
public class FilesDao extends BaseHibernateDao<File, Long> {

    private static final String FIND_BY_FILENAME_QUERY = "from File where filename=:filename";
    private static final String DELETE_BY_FILENAME_QUERY = "delete File where filename=:filename";
    private static final String PARAMETER_FILENAME = "filename";

    public FilesDao(SessionFactory sessionFactory) {
        super(sessionFactory, File.class);
    }

    public void addFile(String filename, byte[] file) {
        save(new File(filename, file));
    }

    public File getFile(String filename) {
        return currentSession()
                .createQuery(FIND_BY_FILENAME_QUERY, File.class)
                .setParameter(PARAMETER_FILENAME, filename)
                .getSingleResultOrNull();
    }

    public void deleteFile(String filename) {
        currentSession()
                .createMutationQuery(DELETE_BY_FILENAME_QUERY)
                .setParameter(PARAMETER_FILENAME, filename)
                .executeUpdate();
    }
}
