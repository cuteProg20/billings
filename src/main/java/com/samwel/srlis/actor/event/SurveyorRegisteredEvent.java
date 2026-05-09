// package com.samwel.srlis.actor.event
package com.samwel.srlis.actor.event;

import com.samwel.srlis.actor.entity.Surveyor;
import com.samwel.srlis.actor.entity.User;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class SurveyorRegisteredEvent extends ApplicationEvent {

    private final Surveyor surveyor;
    private final User createdByUser;

    public SurveyorRegisteredEvent(Object source, Surveyor surveyor, User createdByUser) {
        super(source);
        this.surveyor = surveyor;
        this.createdByUser = createdByUser;
    }
}