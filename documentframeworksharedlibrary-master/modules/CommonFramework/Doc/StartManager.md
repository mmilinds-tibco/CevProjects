# StartManager

## Description

StartManager utility is used skip starter components from default startup during appnode start.

The process or component names and the desired state can be provided in comma delimited list as part of module property can be provided via environmental variable with same name. That also holds for the other properties in the list.The SM_DefaultState property determines the initial state of each component being START, STOP or DEFAULT (as per design).

Note: As per BW CE HF04 there is also an out-of-the-box feature from TIBCO.

## Global Variables

| **Name**                                       | **Type**    | **Description**                                                     |**Sample Values**|
|------------------------------------------------|-------------|---------------------------------------------------------------------|-------------|
|`CommonCore.StartManager.SM_BaseDelaySec`       | Integer     | Specifies base delay in seconds for the manager to check component state during startup as per exponential backoff algorithm|1|
|`CommonCore.StartManager.SM_MaxDelaySec`        | String      | Specifies the max delay in seconds for the manager to check component state during startup as per exponential backoff algorithm|60|
|`CommonCore.StartManager.SM_MaxRetries`         | String      | Specifies the max number of attempts for the manager to check component state during startup as per exponential backoff algorithm|23|
|`CommonCore.StartManager.SM_DefaultState`       | String      | Specifies the default state of any component during startup START, STOP or DEFAULT (as per design)|DEFAULT|
|`CommonCore.StartManager.SM_StartersList`       | String      | Specifies a comma delimited list of components and the desired state. Componentname or process starter name can be used follow by comma and the desired state (START,STOP,DEFAULT) e.g. MyComponent1:START,MyComponent2.STOP|MQTechPlugin.ComponentMQReceiver:START,MQTechPlugin.ComponentMQTextReceiver:START|
