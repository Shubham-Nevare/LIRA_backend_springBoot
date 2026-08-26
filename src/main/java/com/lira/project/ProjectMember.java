package com.lira.project;

import com.lira.user.AppUser;
import jakarta.persistence.*;
import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.Objects;

@Entity
@Table(name = "project_members")
@IdClass(ProjectMember.ProjectMemberId.class)
public class ProjectMember {

    @Id
    @ManyToOne
    @JoinColumn(name = "project_id")
    private Project project;

    @Id
    @ManyToOne
    @JoinColumn(name = "user_id")
    private AppUser user;

    @Column(name = "joined_at", nullable = false)
    private OffsetDateTime joinedAt;

    @PrePersist
    void prePersist() {
        joinedAt = OffsetDateTime.now();
    }

    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }
    public AppUser getUser() { return user; }
    public void setUser(AppUser user) { this.user = user; }
    public OffsetDateTime getJoinedAt() { return joinedAt; }

    public static class ProjectMemberId implements Serializable {
        private Long project;
        private Long user;

        public ProjectMemberId() {}

        public ProjectMemberId(Long project, Long user) {
            this.project = project;
            this.user = user;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof ProjectMemberId that)) return false;
            return Objects.equals(project, that.project) && Objects.equals(user, that.user);
        }

        @Override
        public int hashCode() {
            return Objects.hash(project, user);
        }
    }
}
