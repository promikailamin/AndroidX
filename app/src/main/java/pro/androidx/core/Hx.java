package pro.androidx.core;

import com.besome.sketch.beans.BlockBean;
import com.besome.sketch.beans.ComponentBean;
import com.besome.sketch.beans.EventBean;
import com.besome.sketch.beans.ProjectFileBean;
import com.besome.sketch.beans.ViewBean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import pro.androidx.project.ProjectSettings;
import pro.androidx.components.ComponentExtraCode;
import pro.androidx.utility.LayoutXmlInspector;
import pro.androidx.utility.ProjectLayoutSync;
import pro.androidx.viewbinding.ViewBindingBuilder;

public class Hx {

    private final ProjectFileBean projectFileBean;
    private final jq jq;
    private final ArrayList<Event> viewEvents = new ArrayList<>();
    private final ArrayList<Event> componentEvents = new ArrayList<>();
    private final ArrayList<ActivityEvent> activityEvents = new ArrayList<>();
    private final ArrayList<Event> authEvents = new ArrayList<>();
    private final ArrayList<Event> drawerViewEvents = new ArrayList<>();
    private final ArrayList<ComponentCallback> callbackEvents = new ArrayList<>();
    private final ArrayList<String> imports = new ArrayList<>();
    private final HashMap<String, String> activityLifecycleEvents = new HashMap<>();
    private final Boolean isViewBindingEnabled;
    private final String drawerBindingPrefix;
    public String k = "";
    public String l = "";

    public Hx(jq logicHolder, ProjectFileBean projectFileBean, eC eC) {
        jq = logicHolder;
        this.projectFileBean = projectFileBean;

        ProjectSettings projectSettings = new ProjectSettings(logicHolder.sc_id);
        isViewBindingEnabled = projectSettings.getValue(ProjectSettings.SETTING_ENABLE_VIEWBINDING, "false").equals("true");

        String effectiveXmlName = Jx.getEffectiveXmlName(eC.a, projectFileBean);
        LayoutXmlInspector.Result physicalLayout = LayoutXmlInspector.parseLayout(eC.a, effectiveXmlName);
        ArrayList<ViewBean> views;
        if (physicalLayout != null) {
            views = physicalLayout.toViewBeans();
        } else {
            String modelXmlName = effectiveXmlName != null ? effectiveXmlName : projectFileBean.getXmlName();
            views = new ArrayList<>(eC.d(modelXmlName));
            if (projectFileBean.hasActivityOption(ProjectFileBean.OPTION_ACTIVITY_FAB)) {
                ViewBean fab = eC.h(modelXmlName);
                if (fab != null) {
                    views.add(fab);
                }
            }
        }
        String resolvedDrawerPrefix = "binding.drawer";
        if (isViewBindingEnabled) {
            resolvedDrawerPrefix = resolveDrawerBindingPrefix(physicalLayout);
        }
        drawerBindingPrefix = resolvedDrawerPrefix;
        for (ViewBean view : views) {
            if (view == null || !view.hasViewId()) {
                continue;
            }
            viewEvents.add(new Event(this, isViewBindingEnabled ? "binding." + ViewBindingBuilder.generateParameterFromId(view.id) : view.id, view.getClassInfo(), isViewBindingEnabled));
        }

        ArrayList<ComponentBean> components = eC.e(projectFileBean.getJavaName());
        for (ComponentBean componentBean : components) {
            int type = componentBean.type;
            if (type == ComponentBean.COMPONENT_TYPE_FIREBASE_AUTH || type == ComponentBean.COMPONENT_TYPE_INTERSTITIAL_AD) {
                authEvents.add(new Event(this, componentBean.componentId, componentBean.getClassInfo(), isViewBindingEnabled));
            } else {
                componentEvents.add(new Event(this, componentBean.componentId, componentBean.getClassInfo(), isViewBindingEnabled));
            }
        }

        if (projectFileBean.hasActivityOption(ProjectFileBean.OPTION_ACTIVITY_DRAWER)) {
            ArrayList<ViewBean> drawerViews = Jx.loadViewBeans(eC.a, projectFileBean.getDrawerXmlName(), eC);
            for (ViewBean view : drawerViews) {
                if (view == null || !view.hasViewId()) {
                    continue;
                }
                drawerViewEvents.add(new Event(this, isViewBindingEnabled
                        ? drawerBindingPrefix + "." + ViewBindingBuilder.generateParameterFromId(view.id)
                        : "_drawer_" + view.id, view.getClassInfo(), isViewBindingEnabled));
            }
        }

        a(eC.g(projectFileBean.getJavaName()), eC.b(projectFileBean.getJavaName()));
    }

    private String resolveDrawerBindingPrefix(LayoutXmlInspector.Result physicalLayout) {
        if (physicalLayout == null) {
            return "binding.drawer";
        }
        String drawerLayoutName = ProjectLayoutSync.normalizeLayoutFileName(projectFileBean.getDrawerXmlName());
        String drawerLayoutBare = drawerLayoutName != null && drawerLayoutName.endsWith(".xml")
                ? drawerLayoutName.substring(0, drawerLayoutName.length() - 4)
                : drawerLayoutName;
        for (LayoutXmlInspector.Element element : physicalLayout.elements) {
            if (!"include".equals(element.simpleName) || !element.hasId || element.id == null || element.id.isEmpty()) {
                continue;
            }
            String layoutName = LayoutXmlInspector.normalizeLayoutReference(element.getAttribute("layout"));
            if (drawerLayoutBare != null && drawerLayoutBare.equals(layoutName)) {
                return "binding." + ViewBindingBuilder.generateParameterFromId(element.id);
            }
        }
        // If there is a single include and it was renamed, use its generated binding field.
        LayoutXmlInspector.Element include = null;
        for (LayoutXmlInspector.Element element : physicalLayout.elements) {
            if ("include".equals(element.simpleName) && element.hasId && element.id != null && !element.id.isEmpty()) {
                if (include != null) {
                    include = null;
                    break;
                }
                include = element;
            }
        }
        if (include != null) {
            return "binding." + ViewBindingBuilder.generateParameterFromId(include.id);
        }
        return "binding.drawer";
    }

    public String getOnActivityResultSwitchCases() {
        StringBuilder sb = new StringBuilder(4096);
        for (ComponentCallback value : callbackEvents) {
            String code = value.getCode();
            if (sb.length() > 0 && !code.isEmpty()) {
                sb.append(Jx.EOL);
                sb.append(Jx.EOL);
            }
            sb.append(code);
        }
        return sb.toString();
    }

    private void addCallbackEvents(int targetType, String targetId, String eventName, String eventLogic) {
        boolean hasOnSuccessLogic = eventName.equals("onPictureTaken") || eventName.equals("onAccountPicker") || eventName.equals("onFilesPicked");
        boolean hasOnCancelledLogic = eventName.equals("onPictureTakenCancel") || eventName.equals("onFilesPickedCancel") || eventName.equals("onAccountPickerCancelled");

        boolean alreadyRegistered = false;
        for (ComponentCallback next : callbackEvents) {
            if (next.componentName.equals(targetId)) {
                if (hasOnSuccessLogic) {
                    next.setOnSuccessLogic(eventLogic);
                    return;
                } else if (hasOnCancelledLogic) {
                    next.setOnCancelledLogic(eventLogic);
                    return;
                } else {
                    alreadyRegistered = true;
                }
            }
        }
        if (!alreadyRegistered) {
            ComponentCallback event = new ComponentCallback(targetType, targetId);
            if (hasOnSuccessLogic) {
                event.setOnSuccessLogic(eventLogic);
            } else if (hasOnCancelledLogic) {
                event.setOnCancelledLogic(eventLogic);
            }
            callbackEvents.add(event);
        }
    }

    private void addActivityEvent(String eventName, String eventLogic) {
        ActivityEvent target = null;

        for (ActivityEvent next : activityEvents) {
            if (next.name.equals(eventName)) {
                target = next;
                break;
            }
        }

        if (target == null) {
            target = new ActivityEvent(eventName);
            activityEvents.add(target);
        }
        target.setLogic(eventLogic);
    }

    public void addLifecycleEvent(String eventName, String viewType, String viewId) {
        if (!activityLifecycleEvents.containsKey(eventName)) {
            activityLifecycleEvents.put(eventName, Lx.getDefaultActivityLifecycleCode(eventName, viewType, isViewBindingEnabled ? "binding." + ViewBindingBuilder.generateParameterFromId(viewId) : viewId));
        }
    }

    private void a(ArrayList<EventBean> events, HashMap<String, ArrayList<BlockBean>> logicBlocks) {
        for (EventBean eventBean : events) {
            ArrayList<BlockBean> eventLogicBlocks = logicBlocks.get(eventBean.targetId + "_" + eventBean.eventName);
            String eventLogic = (eventLogicBlocks == null || eventLogicBlocks.isEmpty()) ? "" :
                    new Fx(projectFileBean.getActivityName(), jq, eventLogicBlocks, isViewBindingEnabled).a();

            switch (eventBean.eventType) {
                case EventBean.EVENT_TYPE_VIEW:
                    addViewListeners(eventBean.targetId, eventBean.eventName, eventLogic);
                    break;

                case EventBean.EVENT_TYPE_COMPONENT:
                    switch (eventBean.targetType) {
                        case ComponentBean.COMPONENT_TYPE_FIREBASE_AUTH:
                        case ComponentBean.COMPONENT_TYPE_INTERSTITIAL_AD:
                            addCallbackEvents(eventBean.targetId, eventBean.eventName, eventLogic);
                            break;

                        case ComponentBean.COMPONENT_TYPE_CAMERA:
                        case ComponentBean.COMPONENT_TYPE_FILE_PICKER:
                        case ComponentBean.COMPONENT_TYPE_FIREBASE_AUTH_GOOGLE_LOGIN:
                            addCallbackEvents(eventBean.targetType, eventBean.targetId, eventBean.eventName, eventLogic);
                            break;

                        default:
                            addViewImports(eventBean.targetId, eventBean.eventName, eventLogic);
                    }
                    break;

                case EventBean.EVENT_TYPE_ACTIVITY:
                    addActivityEvent(eventBean.eventName, eventLogic);
                    break;

                case EventBean.EVENT_TYPE_DRAWER_VIEW:
                    addDrawerEvents(eventBean.targetId, eventBean.eventName, eventLogic);
                    break;

                default:
            }
        }
    }

    public String generateActivityLifecycleEventCode() {
        StringBuilder sb = new StringBuilder(4096);
        for (Map.Entry<String, String> event : activityLifecycleEvents.entrySet()) {
            String name = event.getKey();
            String logic = event.getValue();

            boolean found = false;
            for (ActivityEvent next : activityEvents) {
                if (next.name.equals(name)) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                ActivityEvent a = new ActivityEvent(name);
                a.setLogic(logic);
                activityEvents.add(a);
            }
        }

        for (ActivityEvent value : activityEvents) {
            String code = value.getCode();
            if (sb.length() > 0 && !code.isEmpty()) {
                sb.append(Jx.EOL);
                sb.append(Jx.EOL);
            }
            sb.append(code);
        }
        return sb.toString();
    }

    private void addViewImports(String targetId, String eventName, String eventLogic) {
        for (Event next : componentEvents) {
            if (next.id.equals(targetId)) {
                next.addEvent(targetId, eventName, eventLogic);
                return;
            }
        }
    }

    public String generateComponentEvents() {
        StringBuilder sb = new StringBuilder(4096);
        ComponentExtraCode componentExtraCode = new ComponentExtraCode(this, sb);
        for (Event next : componentEvents) {
            componentExtraCode.s(next.generateEvent());
        }
        return sb.toString();
    }

    private void addDrawerEvents(String targetId, String eventName, String eventLogic) {
        // Newer drawer events carry the "_drawer_" prefix on targetId (namespaced logic keys);
        // strip it to resolve the drawer Event. Legacy events stored the raw id.
        String rawId = targetId.startsWith("_drawer_") ? targetId.substring("_drawer_".length()) : targetId;
        for (Event next : drawerViewEvents) {
            if (next.id.equals(isViewBindingEnabled ? drawerBindingPrefix + "." + ViewBindingBuilder.generateParameterFromId(rawId) : "_drawer_" + rawId)) {
                next.addEvent(targetId, eventName, eventLogic);
                return;
            }
        }
    }

    public String generateDrawerEvents() {
        StringBuilder sb = new StringBuilder(4096);
        for (Event drawerViewEvent : drawerViewEvents) {
            String eventCodes = drawerViewEvent.generateEvent();
            if (sb.length() > 0 && !eventCodes.isEmpty()) {
                sb.append(Jx.EOL);
                sb.append(Jx.EOL);
            }
            sb.append(eventCodes);
        }
        return sb.toString();
    }

    private void addCallbackEvents(String targetId, String eventName, String eventLogic) {
        for (Event next : authEvents) {
            if (next.id.equals(targetId)) {
                next.addEvent(targetId, eventName, eventLogic);
                return;
            }
        }
    }

    /**
     * @return {@link Hx#imports}
     */
    public ArrayList<String> getImports() {
        return imports;
    }

    private void addViewListeners(String targetId, String eventName, String eventLogic) {
        for (Event next : viewEvents) {
            if (next.id.equals(isViewBindingEnabled ? "binding." + ViewBindingBuilder.generateParameterFromId(targetId) : targetId)) {
                next.addEvent(targetId, eventName, eventLogic);
                return;
            }
        }
    }

    public String generateAuthEvents() {
        StringBuilder sb = new StringBuilder(4096);
        for (Event authEvent : authEvents) {
            String event = authEvent.generateEvent();
            if (sb.length() > 0 && !event.isEmpty()) {
                sb.append(Jx.EOL);
                sb.append(Jx.EOL);
            }
            sb.append(event);
        }
        return sb.toString();
    }

    public String generateViewEvents() {
        StringBuilder sb = new StringBuilder(4096);
        for (Event value : viewEvents) {
            String event = value.generateEvent();
            if (sb.length() > 0 && !event.isEmpty()) {
                sb.append(Jx.EOL);
                sb.append(Jx.EOL);
            }
            sb.append(event);
        }
        return sb.toString();
    }

    private static class ActivityEvent {

        private final String name;
        private String logic = "";
        private String targetId = "";

        private ActivityEvent(String name) {
            this.name = name;
        }

        private String getCode() {
            return Lx.getEventCode(targetId, name, logic);
        }

        private void setLogic(String logic) {
            this.logic = logic;
        }

        private void setTargetId(String targetId) {
            this.targetId = targetId;
        }
    }

    private static class ComponentCallback {

        private final int componentId;
        private final String componentName;
        private String onSuccessCode = "";
        private String onCancelledCode = "";

        private ComponentCallback(int componentId, String componentName) {
            this.componentId = componentId;
            this.componentName = componentName;
        }

        private void setOnCancelledLogic(String onCancelledLogic) {
            onCancelledCode = onCancelledLogic;
        }

        private void setOnSuccessLogic(String onSuccessLogic) {
            onSuccessCode = onSuccessLogic;
        }

        private String getCode() {
            return Lx.getOnActivityResultCode(componentId, componentName, onSuccessCode, onCancelledCode);
        }
    }

    private static class Event {
        private final Hx hx;
        private final String id;
        private final ArrayList<ComponentEvents> listeners = new ArrayList<>();

        private Event(Hx hx, String id, Gx classInfo, boolean isViewBindingEnabled) {
            this.hx = hx;
            this.id = id;

            String[] listeners = oq.getListenersForClass(classInfo);
            if (listeners.length > 0) {
                for (String listener : listeners) {
                    /* Found functionally same instructions in vanilla AndroidX, keep it this way */
                    if (!this.listeners.contains(listener)) {
                        this.listeners.add(new ComponentEvents(listener));
                    }
                }

                switch (classInfo.getClassName()) {
                    case "FirebaseDB":
                    case "FirebaseStorage":
                    case "FirebaseAuth":
                    case "Gyroscope":
                    case "FragmentAdapter":
                    case "WebView":
                    case "MapView":
                    case "InterstitialAd":
                    case "RequestNetwork":
                    case "BluetoothConnect":
                        for (ComponentEvents value : this.listeners) {
                            value.isInitialized = true;
                        }
                        break;

                    default:
                }
            }
        }

        private String generateEvent() {
            StringBuilder sb = new StringBuilder(4096);
            for (ComponentEvents value : listeners) {
                String event = value.generateEvent(id);
                if (sb.length() > 0 && !event.isEmpty()) {
                    sb.append(Jx.EOL);
                    sb.append(Jx.EOL);
                }
                sb.append(event);
            }

            return sb.toString();
        }

        private void addEvent(String targetId, String eventName, String eventLogic) {
            for (ComponentEvents listener : listeners) {
                for (ActivityEvent activityEvent : listener.activityEvents) {
                    if (activityEvent.name.equals(eventName)) {
                        activityEvent.setLogic(eventLogic);
                        activityEvent.setTargetId(targetId);
                        listener.isInitialized = true;
                    }
                }

                if (listener.isInitialized) {
                    hx.imports.addAll(mq.d(listener.listenerName));
                }
            }
        }

    }

    private static class ComponentEvents {

        private final String listenerName;
        private final ArrayList<ActivityEvent> activityEvents;
        /**
         * Probably "if associated to a Component"/"got its code added"
         */
        private boolean isInitialized = false;

        private ComponentEvents(String listenerName) {
            this.listenerName = listenerName;
            activityEvents = new ArrayList<>();
            for (String eventName : oq.getEventsForListener(listenerName)) {
                activityEvents.add(new ActivityEvent(eventName));
            }
        }

        private String generateEvent(String componentName) {
            if (!isInitialized) {
                return "";
            }
            StringBuilder eventsCode = new StringBuilder(4096);
            for (ActivityEvent activityEvent : activityEvents) {
                String code = activityEvent.getCode();
                if (eventsCode.length() > 0 && !code.isEmpty()) {
                    eventsCode.append(Jx.EOL);
                    eventsCode.append(Jx.EOL);
                }
                eventsCode.append(code);
            }
            return Lx.getListenerCode(listenerName, componentName, eventsCode.toString());
        }
    }
}
