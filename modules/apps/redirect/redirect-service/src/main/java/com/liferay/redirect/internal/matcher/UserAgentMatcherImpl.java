/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.redirect.internal.matcher;

import com.liferay.portal.configuration.metatype.bnd.util.ConfigurableUtil;
import com.liferay.portal.kernel.util.ArrayUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.redirect.configuration.CrawlerUserAgentsConfiguration;
import com.liferay.redirect.matcher.UserAgentMatcher;

import java.util.Map;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;

/**
 * @author Alicia García
 */
@Component(
	configurationPid = "com.liferay.redirect.configuration.CrawlerUserAgentsConfiguration",
	service = UserAgentMatcher.class
)
public class UserAgentMatcherImpl implements UserAgentMatcher {

	@Override
	public boolean isCrawlerUserAgent(String userAgent) {
		if (Validator.isNull(userAgent) ||
			ArrayUtil.isEmpty(_crawlerUserAgents)) {

			return false;
		}

		userAgent = StringUtil.toLowerCase(userAgent);

		for (String crawlerUserAgent : _crawlerUserAgents) {
			if (userAgent.contains(crawlerUserAgent)) {
				return true;
			}
		}

		return false;
	}

	@Activate
	@Modified
	protected void activate(Map<String, Object> properties) {
		CrawlerUserAgentsConfiguration crawlerUserAgentsConfiguration =
			ConfigurableUtil.createConfigurable(
				CrawlerUserAgentsConfiguration.class, properties);

		String[] crawlerUserAgents =
			crawlerUserAgentsConfiguration.crawlerUserAgents();

		String[] lowerCaseCrawlerUserAgents =
			new String[crawlerUserAgents.length];

		for (int index = 0; index < crawlerUserAgents.length; index++) {
			lowerCaseCrawlerUserAgents[index] = StringUtil.toLowerCase(
				crawlerUserAgents[index]);
		}

		_crawlerUserAgents = lowerCaseCrawlerUserAgents;
	}

	private volatile String[] _crawlerUserAgents;

}