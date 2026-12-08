package checks;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.beanutils.BeanUtilsBean;
import org.springframework.beans.PropertyAccessor;

class S4512_Company {

  void fun(PropertyAccessor pa) throws Exception {
    S4512_Company bean = new S4512_Company();
    java.util.Map<String, Object> map = new java.util.HashMap();
    BeanUtils.populate(bean, map);
    BeanUtils.setProperty(bean, "name", "value");
    BeanUtilsBean bub = new BeanUtilsBean();
    bub.populate(bean, map);
    bub.setProperty(bean, "name", "value");
    pa.setPropertyValue("name", bean);
    pa.setPropertyValues(map);
  }
}
