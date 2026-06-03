package com.authengine.dao.interfaces;

import com.authengine.model.AccessRequest;
import java.util.List;

/**
 * DAO contract for access_requests table operations.
 */
public interface IAccessRequestDAO {

    /** Save a new request submitted by a user. */
    void save(AccessRequest request) throws Exception;

    /** Find all requests — used by admin inbox. */
    List<AccessRequest> findAll() throws Exception;

    /** Find only PENDING requests — for admin badge count. */
    List<AccessRequest> findPending() throws Exception;

    /** Count of PENDING requests — for sidebar badge. */
    int countPending() throws Exception;

    /** Find all requests submitted by a specific user. */
    List<AccessRequest> findByUserId(int userId) throws Exception;

    /** Find a single request by its ID. */
    AccessRequest findById(int id) throws Exception;

    /** Update status to APPROVED or REJECTED with reviewer info. */
    void updateStatus(int requestId, String status,
                      int reviewedBy, String reviewNote) throws Exception;

    /** Check if user already has a PENDING request for same permission. */
    boolean hasPendingRequest(int userId, String permissionName) throws Exception;
}