package com.seowon.coding.domain.model;


import lombok.Builder;

import javax.swing.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class PermissionChecker {

    /**
     * TODO #7: 코드를 최적화하세요
     * 테스트 코드`PermissionCheckerTest`를 활용하시면 작업 결과를 검증 할 수 있습니다.
     */
    public static boolean hasPermission(
            String userId,
            String targetResource,
            String targetAction,
            List<User> users,
            List<UserGroup> groups,
            List<Policy> policies
    ) {

        Map<String, User> userMap = new HashMap<>();
        for (User user : users) {
            userMap.put(user.id, user);
        }

        Map<String, UserGroup> groupMap = new HashMap<>();
        for (UserGroup group : groups) {
            groupMap.put(group.id, group);
        }

        Map<String, Policy> policyMap = new HashMap<>();
        for (Policy policy : policies) {
            policyMap.put(policy.id, policy);
        }

        User user = userMap.get(userId);
        if (user == null) return false;

        for (String groupId : user.groupIds) {
            UserGroup group = groupMap.get(groupId);
            if (group == null) continue;

            for (String policyId : group.policyIds) {
                Policy policy = policyMap.get(policyId);
                if (policy == null) continue;

                for (Statement statement : policy.statements) {
                    if (statement.actions.contains(targetAction) &&
                            statement.resources.contains(targetResource)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }
}

class User {
    String id;
    List<String> groupIds;

    public User(String id, List<String> groupIds) {
        this.id = id;
        this.groupIds = groupIds;
    }
}

class UserGroup {
    String id;
    List<String> policyIds;

    public UserGroup(String id, List<String> policyIds) {
        this.id = id;
        this.policyIds = policyIds;
    }
}

class Policy {
    String id;
    List<Statement> statements;

    public Policy(String id, List<Statement> statements) {
        this.id = id;
        this.statements = statements;
    }
}

class Statement {
    List<String> actions;
    List<String> resources;

    @Builder
    public Statement(List<String> actions, List<String> resources) {
        this.actions = actions;
        this.resources = resources;
    }
}