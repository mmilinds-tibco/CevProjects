<?xml version="1.0" encoding="ASCII"?>
<emulation:EmulationData xmlns:emulation="http:///emulation.ecore" isBW="true" location="CommonFramework">
  <ProcessNode Id="CommonCore.Mediation.ConfigLoader.ConfigurationLoadActivator" Name="CommonCore.Mediation.ConfigLoader.ConfigurationLoadActivator" ModelType="BW" moduleName="CommonFramework">
    <Operation Name="onStartup" serviceName="ModuleActivator">
      <Inputs Id="c42f0b87-d41c-468d-b25b-d9ec604a9ec3CommonFramework_CommonCore.Mediation.ConfigLoader.ConfigurationLoadActivator_onStartup_Request" Name="Request" isDefault="true"/>
    </Operation>
    <Operation Name="onShutdown" serviceName="ModuleActivator">
      <Inputs Id="22c94ba0-04dc-4b06-a4ff-8cef93a9a3b2CommonFramework_CommonCore.Mediation.ConfigLoader.ConfigurationLoadActivator_onShutdown_Request" Name="Request" isDefault="true"/>
    </Operation>
  </ProcessNode>
  <ProcessNode Id="CommonCore.Mediation.ConfigLoader.DummyConfigProcess" Name="CommonCore.Mediation.ConfigLoader.DummyConfigProcess" ModelType="BW" moduleName="CommonFramework">
    <Operation Name="callProcess" serviceName="CommonCore.Mediation.ConfigLoader.DummyConfigProcess">
      <Inputs Id="8fa2525d-012c-4c5f-ad1f-d7504d3bc99bCommonFramework_CommonCore.Mediation.ConfigLoader.DummyConfigProcess_callProcess_Start" Name="Start" isDefault="true" type="CALLPROCESS"/>
    </Operation>
  </ProcessNode>
  <ProcessNode Id="CommonCore.Mediation.ConfigLoader.GlobalVariableDummyLoader" Name="CommonCore.Mediation.ConfigLoader.GlobalVariableDummyLoader" ModelType="BW" moduleName="CommonFramework">
    <Operation Name="callProcess" serviceName="CommonCore.Mediation.ConfigLoader.GlobalVariableDummyLoader">
      <Inputs Id="f1510216-75a3-46c3-86b0-a7fb9a103a56CommonFramework_CommonCore.Mediation.ConfigLoader.GlobalVariableDummyLoader_callProcess_Start" Name="Start" isDefault="true" type="CALLPROCESS"/>
    </Operation>
  </ProcessNode>
  <ProcessNode Id="CommonCore.Mediation.ConfigLoader.GlobalVariableModuleLoader" Name="CommonCore.Mediation.ConfigLoader.GlobalVariableModuleLoader" ModelType="BW" moduleName="CommonFramework">
    <Operation Name="callProcess" serviceName="CommonCore.Mediation.ConfigLoader.GlobalVariableModuleLoader">
      <Inputs Id="afcf0be1-a2d6-49c1-a159-543aa31488e7CommonFramework_CommonCore.Mediation.ConfigLoader.GlobalVariableModuleLoader_callProcess_Start" Name="Start" isDefault="true" type="CALLPROCESS"/>
    </Operation>
  </ProcessNode>
  <ProcessNode Id="CommonCore.Mediation.ConfigLoader.GlobalVariablesLoader" Name="CommonCore.Mediation.ConfigLoader.GlobalVariablesLoader" ModelType="BW" moduleName="CommonFramework">
    <Operation Name="callProcess" serviceName="CommonCore.Mediation.ConfigLoader.GlobalVariablesLoader">
      <Inputs Id="9faa3b29-1bf7-4474-b0da-b16d901aa96eCommonFramework_CommonCore.Mediation.ConfigLoader.GlobalVariablesLoader_callProcess_Start" Name="Start" isDefault="true" type="CALLPROCESS"/>
    </Operation>
  </ProcessNode>
  <ProcessNode Id="CommonCore.Mediation.ConfigLoader.LoadConfigDefinitions" Name="CommonCore.Mediation.ConfigLoader.LoadConfigDefinitions" ModelType="BW" moduleName="CommonFramework">
    <Operation Name="callProcess" serviceName="CommonCore.Mediation.ConfigLoader.LoadConfigDefinitions">
      <Inputs Id="dce5ccc8-610c-41d9-a9aa-23fc60441961CommonFramework_CommonCore.Mediation.ConfigLoader.LoadConfigDefinitions_callProcess_Start" Name="Start" isDefault="true" type="CALLPROCESS"/>
    </Operation>
  </ProcessNode>
  <ProcessNode Id="CommonCore.Mediation.ConfigLoader.LoadConfigurations" Name="CommonCore.Mediation.ConfigLoader.LoadConfigurations" ModelType="BW" moduleName="CommonFramework">
    <Operation Name="callProcess" serviceName="CommonCore.Mediation.ConfigLoader.LoadConfigurations">
      <Inputs Id="90f95599-1c86-4198-90dd-5fc9d453debeCommonFramework_CommonCore.Mediation.ConfigLoader.LoadConfigurations_callProcess_Start" Name="Start" isDefault="true" type="CALLPROCESS"/>
    </Operation>
  </ProcessNode>
  <ProcessNode Id="CommonCore.Mediation.Internal.Send.SendDocument" Name="CommonCore.Mediation.Internal.Send.SendDocument" ModelType="BW" moduleName="CommonFramework">
    <Operation Name="callProcess" serviceName="CommonCore.Mediation.Internal.Send.SendDocument">
      <Inputs Id="d20a3b60-3941-45b8-afb5-107e8edb4fe8CommonFramework_CommonCore.Mediation.Internal.Send.SendDocument_callProcess_Start" Name="Start" isDefault="true" type="CALLPROCESS"/>
    </Operation>
  </ProcessNode>
  <ProcessNode Id="CommonCore.Mediation.Render.RenderDocument" Name="CommonCore.Mediation.Render.RenderDocument" ModelType="BW" moduleName="CommonFramework">
    <Operation Name="callProcess" serviceName="CommonCore.Mediation.Render.RenderDocument">
      <Inputs Id="8e801db7-f08a-4139-9e3b-7eed83a13d20CommonFramework_CommonCore.Mediation.Render.RenderDocument_callProcess_Start" Name="Start" isDefault="true" type="CALLPROCESS"/>
    </Operation>
  </ProcessNode>
  <ProcessNode Id="CommonCore.Mediation.Utilities.Documents.RemoveDocFromStore" Name="CommonCore.Mediation.Utilities.Documents.RemoveDocFromStore" ModelType="BW" moduleName="CommonFramework">
    <Operation Name="callProcess" serviceName="CommonCore.Mediation.Utilities.Documents.RemoveDocFromStore">
      <Inputs Id="675a78dc-5192-469e-bdd7-8606c201fd72CommonFramework_CommonCore.Mediation.Utilities.Documents.RemoveDocFromStore_callProcess_Start" Name="Start" isDefault="true" type="CALLPROCESS"/>
    </Operation>
  </ProcessNode>
  <ProcessNode Id="CommonCore.Mediation.Utilities.Documents.RetrieveDocProperties" Name="CommonCore.Mediation.Utilities.Documents.RetrieveDocProperties" ModelType="BW" moduleName="CommonFramework">
    <Operation Name="callProcess" serviceName="CommonCore.Mediation.Utilities.Documents.RetrieveDocProperties">
      <Inputs Id="0275205f-b757-4edf-ae83-ec1bc6338554CommonFramework_CommonCore.Mediation.Utilities.Documents.RetrieveDocProperties_callProcess_Start" Name="Start" isDefault="true" type="CALLPROCESS"/>
    </Operation>
  </ProcessNode>
  <ProcessNode Id="CommonCore.Mediation.Utilities.Documents.UpdateDocProperties" Name="CommonCore.Mediation.Utilities.Documents.UpdateDocProperties" ModelType="BW" moduleName="CommonFramework">
    <Operation Name="callProcess" serviceName="CommonCore.Mediation.Utilities.Documents.UpdateDocProperties">
      <Inputs Id="a31df0e2-da96-43b5-818b-a3348f5952ffCommonFramework_CommonCore.Mediation.Utilities.Documents.UpdateDocProperties_callProcess_Start" Name="Start" isDefault="true" type="CALLPROCESS"/>
    </Operation>
  </ProcessNode>
  <ProcessNode Id="CommonCore.Mediation.Utilities.Extract.ExtractFromXml" Name="CommonCore.Mediation.Utilities.Extract.ExtractFromXml" ModelType="BW" moduleName="CommonFramework">
    <Operation Name="callProcess" serviceName="CommonCore.Mediation.Utilities.Extract.ExtractFromXml">
      <Inputs Id="07f112f3-7319-4aa1-b33e-92bf453d1b3bCommonFramework_CommonCore.Mediation.Utilities.Extract.ExtractFromXml_callProcess_Start" Name="Start" isDefault="true" type="CALLPROCESS"/>
    </Operation>
  </ProcessNode>
  <ProcessNode Id="CommonCore.Mediation.Utilities.Extract.ExtractXmlFragment" Name="CommonCore.Mediation.Utilities.Extract.ExtractXmlFragment" ModelType="BW" moduleName="CommonFramework">
    <Operation Name="callProcess" serviceName="CommonCore.Mediation.Utilities.Extract.ExtractXmlFragment">
      <Inputs Id="fcd17e30-58c6-4750-acf7-a7e66a6d6f1cCommonFramework_CommonCore.Mediation.Utilities.Extract.ExtractXmlFragment_callProcess_Start" Name="Start" isDefault="true" type="CALLPROCESS"/>
    </Operation>
  </ProcessNode>
  <ProcessNode Id="CommonCore.Mediation.Utilities.Globals.GetGlobalVars" Name="CommonCore.Mediation.Utilities.Globals.GetGlobalVars" ModelType="BW" moduleName="CommonFramework">
    <Operation Name="callProcess" serviceName="CommonCore.Mediation.Utilities.Globals.GetGlobalVars">
      <Inputs Id="33c9a2a0-e1d9-439a-8154-e6f82e0e60e6CommonFramework_CommonCore.Mediation.Utilities.Globals.GetGlobalVars_callProcess_Start" Name="Start" isDefault="true" type="CALLPROCESS"/>
    </Operation>
  </ProcessNode>
  <ProcessNode Id="CommonCore.Mediation.Utilities.HTTP.ExecuteHTTPRequest" Name="CommonCore.Mediation.Utilities.HTTP.ExecuteHTTPRequest" ModelType="BW" moduleName="CommonFramework">
    <Operation Name="callProcess" serviceName="CommonCore.Mediation.Utilities.HTTP.ExecuteHTTPRequest">
      <Inputs Id="e587f945-b19c-4ae8-a01c-89bb54ff8af4CommonFramework_CommonCore.Mediation.Utilities.HTTP.ExecuteHTTPRequest_callProcess_Start" Name="Start" isDefault="true" type="CALLPROCESS"/>
    </Operation>
  </ProcessNode>
  <ProcessNode Id="CommonCore.Mediation.Utilities.Log.SubmitDocument" Name="CommonCore.Mediation.Utilities.Log.SubmitDocument" ModelType="BW" moduleName="CommonFramework">
    <Operation Name="callProcess" serviceName="CommonCore.Mediation.Utilities.Log.SubmitDocument">
      <Inputs Id="bce5bdf3-5fc7-48aa-8d68-d16b7e9a4720CommonFramework_CommonCore.Mediation.Utilities.Log.SubmitDocument_callProcess_Start" Name="Start" isDefault="true" type="CALLPROCESS"/>
    </Operation>
  </ProcessNode>
  <ProcessNode Id="CommonCore.Mediation.Utilities.Log.SubmitError" Name="CommonCore.Mediation.Utilities.Log.SubmitError" ModelType="BW" moduleName="CommonFramework">
    <Operation Name="callProcess" serviceName="CommonCore.Mediation.Utilities.Log.SubmitError">
      <Inputs Id="0e72acbd-036a-424e-9fa2-c66b26726d51CommonFramework_CommonCore.Mediation.Utilities.Log.SubmitError_callProcess_Start" Name="Start" isDefault="true" type="CALLPROCESS"/>
    </Operation>
  </ProcessNode>
  <ProcessNode Id="CommonCore.Mediation.Utilities.Log.SubmitLog" Name="CommonCore.Mediation.Utilities.Log.SubmitLog" ModelType="BW" moduleName="CommonFramework">
    <Operation Name="callProcess" serviceName="CommonCore.Mediation.Utilities.Log.SubmitLog">
      <Inputs Id="859f87eb-5e86-44f3-9338-c1a70a03bd27CommonFramework_CommonCore.Mediation.Utilities.Log.SubmitLog_callProcess_Start" Name="Start" isDefault="true" type="CALLPROCESS"/>
    </Operation>
  </ProcessNode>
  <ProcessNode Id="CommonCore.Mediation.Utilities.Resources.ListResources" Name="CommonCore.Mediation.Utilities.Resources.ListResources" ModelType="BW" moduleName="CommonFramework">
    <Operation Name="callProcess" serviceName="CommonCore.Mediation.Utilities.Resources.ListResources">
      <Inputs Id="f6894a13-ec89-4b53-97f2-108f3c6c80f8CommonFramework_CommonCore.Mediation.Utilities.Resources.ListResources_callProcess_Start" Name="Start" isDefault="true" type="CALLPROCESS"/>
    </Operation>
  </ProcessNode>
  <ProcessNode Id="CommonCore.Mediation.Utilities.Send.SendDocument" Name="CommonCore.Mediation.Utilities.Send.SendDocument" ModelType="BW" moduleName="CommonFramework">
    <Operation Name="callProcess" serviceName="CommonCore.Mediation.Utilities.Send.SendDocument">
      <Inputs Id="a9e25401-b7d1-4eb6-a4f1-e281adc8917cCommonFramework_CommonCore.Mediation.Utilities.Send.SendDocument_callProcess_Start" Name="Start" isDefault="true" type="CALLPROCESS"/>
    </Operation>
  </ProcessNode>
  <ProcessNode Id="CommonCore.Mediation.Utilities.Template.EvaluateExpressions" Name="CommonCore.Mediation.Utilities.Template.EvaluateExpressions" ModelType="BW" moduleName="CommonFramework">
    <Operation Name="callProcess" serviceName="CommonCore.Mediation.Utilities.Template.EvaluateExpressions">
      <Inputs Id="024b2b32-548c-4ae6-86b6-bf03280cfba9CommonFramework_CommonCore.Mediation.Utilities.Template.EvaluateExpressions_callProcess_Start" Name="Start" isDefault="true" type="CALLPROCESS"/>
    </Operation>
  </ProcessNode>
  <ProcessNode Id="CommonCore.Mediation.Utilities.Template.EvaluateGVarExpressions" Name="CommonCore.Mediation.Utilities.Template.EvaluateGVarExpressions" ModelType="BW" moduleName="CommonFramework">
    <Operation Name="callProcess" serviceName="CommonCore.Mediation.Utilities.Template.EvaluateGVarExpressions">
      <Inputs Id="b3753961-748a-44c3-9e84-8d56de362635CommonFramework_CommonCore.Mediation.Utilities.Template.EvaluateGVarExpressions_callProcess_Start" Name="Start" isDefault="true" type="CALLPROCESS"/>
    </Operation>
  </ProcessNode>
  <ProcessNode Id="CommonCore.Test.ExtractModulePropertiesSchema" Name="CommonCore.Test.ExtractModulePropertiesSchema" ModelType="BW" moduleName="CommonFramework">
    <Operation Name="callProcess" serviceName="CommonCore.Test.ExtractModulePropertiesSchema">
      <Inputs Id="4499e8b1-d17a-4713-a2f6-8b2977e8dc27CommonFramework_CommonCore.Test.ExtractModulePropertiesSchema_callProcess_Start" Name="Start" isDefault="true" type="CALLPROCESS"/>
      <Inputs Id="8c245143-9291-4c68-a9d8-a47e91c771e4" Name="NewRequest" type="CALLPROCESS"/>
    </Operation>
  </ProcessNode>
  <ProcessNode Id="CommonException.Mediation.Utilities.ExceptionHandler.ExceptionHandler" Name="CommonException.Mediation.Utilities.ExceptionHandler.ExceptionHandler" ModelType="BW" moduleName="CommonFramework">
    <Operation Name="callProcess" serviceName="CommonException.Mediation.Utilities.ExceptionHandler.ExceptionHandler">
      <Inputs Id="1b9c0e97-a7b7-4075-9fcb-dd4d0d0d22ebCommonFramework_CommonException.Mediation.Utilities.ExceptionHandler.ExceptionHandler_callProcess_Start" Name="Start" isDefault="true" type="CALLPROCESS"/>
    </Operation>
  </ProcessNode>
</emulation:EmulationData>
