package es.um.triclinium.bean;

import java.io.Serializable;

import javax.faces.annotation.FacesConfig;

// Para poder inyectar el FacesContext en los beans
@FacesConfig(version = FacesConfig.Version.JSF_2_3)
public class ConfigurationBean implements Serializable {
}
