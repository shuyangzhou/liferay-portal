/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.monitoring.internal.statistics.portlet;

import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.portal.kernel.monitoring.MonitoringException;
import com.liferay.portal.kernel.monitoring.PortletRequestType;
import com.liferay.portal.monitoring.internal.statistics.RequestStatistics;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * @author Michael C. Han
 * @author Brian Wing Shun Chan
 */
public class PortletSummaryStatisticsImpl implements PortletSummaryStatistics {

	public PortletSummaryStatisticsImpl(
		PortletRequestType portletRequestType,
		ServerStatisticsHelper serverStatisticsHelper) {

		_portletRequestType = portletRequestType;
		_serverStatisticsHelper = serverStatisticsHelper;
	}

	@Override
	public long getAverageTime() {
		List<RequestStatistics> requestStatisticsList = new ArrayList<>();

		for (CompanyStatistics companyStatistics :
				_serverStatisticsHelper.getCompanyStatisticsSet()) {

			requestStatisticsList.addAll(
				companyStatistics.getRequestStatisticsSet(_portletRequestType));
		}

		return _getAverageTime(requestStatisticsList);
	}

	@Override
	public long getAverageTimeByCompany(long companyId)
		throws MonitoringException {

		return getAverageTimeByCompany(
			_serverStatisticsHelper.getCompanyStatistics(companyId));
	}

	@Override
	public long getAverageTimeByCompany(String webId)
		throws MonitoringException {

		return getAverageTimeByCompany(
			_serverStatisticsHelper.getCompanyStatistics(webId));
	}

	@Override
	public long getAverageTimeByPortlet(String portletId)
		throws MonitoringException {

		return _getAverageTime(_getRequestStatisticsList(portletId));
	}

	@Override
	public long getAverageTimeByPortlet(String portletId, long companyId)
		throws MonitoringException {

		CompanyStatistics companyStatistics =
			_serverStatisticsHelper.getCompanyStatistics(companyId);

		RequestStatistics requestStatistics =
			companyStatistics.getRequestStatistics(
				portletId, _portletRequestType);

		return requestStatistics.getAverageTime();
	}

	@Override
	public long getAverageTimeByPortlet(String portletId, String webId)
		throws MonitoringException {

		CompanyStatistics companyStatistics =
			_serverStatisticsHelper.getCompanyStatistics(webId);

		RequestStatistics requestStatistics =
			companyStatistics.getRequestStatistics(
				portletId, _portletRequestType);

		return requestStatistics.getAverageTime();
	}

	@Override
	public long getErrorCount() {
		long errorCount = 0;

		for (CompanyStatistics companyStatistics :
				_serverStatisticsHelper.getCompanyStatisticsSet()) {

			errorCount += getErrorCountByCompany(companyStatistics);
		}

		return errorCount;
	}

	@Override
	public long getErrorCountByCompany(long companyId)
		throws MonitoringException {

		return getErrorCountByCompany(
			_serverStatisticsHelper.getCompanyStatistics(companyId));
	}

	@Override
	public long getErrorCountByCompany(String webId)
		throws MonitoringException {

		return getErrorCountByCompany(
			_serverStatisticsHelper.getCompanyStatistics(webId));
	}

	@Override
	public long getErrorCountByPortlet(String portletId)
		throws MonitoringException {

		long errorCount = 0;

		for (RequestStatistics requestStatistics :
				_getRequestStatisticsList(portletId)) {

			errorCount += requestStatistics.getErrorCount();
		}

		return errorCount;
	}

	@Override
	public long getErrorCountByPortlet(String portletId, long companyId)
		throws MonitoringException {

		return getErrorCountByPortlet(
			portletId, _serverStatisticsHelper.getCompanyStatistics(companyId));
	}

	@Override
	public long getErrorCountByPortlet(String portletId, String webId)
		throws MonitoringException {

		return getErrorCountByPortlet(
			portletId, _serverStatisticsHelper.getCompanyStatistics(webId));
	}

	@Override
	public long getMaxTime() {
		long maxTime = 0;

		for (CompanyStatistics companyStatistics :
				_serverStatisticsHelper.getCompanyStatisticsSet()) {

			maxTime = Math.max(maxTime, getMaxTimeByCompany(companyStatistics));
		}

		return maxTime;
	}

	@Override
	public long getMaxTimeByCompany(long companyId) throws MonitoringException {
		return getMaxTimeByCompany(
			_serverStatisticsHelper.getCompanyStatistics(companyId));
	}

	@Override
	public long getMaxTimeByCompany(String webId) throws MonitoringException {
		return getMaxTimeByCompany(
			_serverStatisticsHelper.getCompanyStatistics(webId));
	}

	@Override
	public long getMaxTimeByPortlet(String portletId)
		throws MonitoringException {

		long maxTime = 0;

		for (RequestStatistics requestStatistics :
				_getRequestStatisticsList(portletId)) {

			maxTime = Math.max(maxTime, requestStatistics.getMaxTime());
		}

		return maxTime;
	}

	@Override
	public long getMaxTimeByPortlet(String portletId, long companyId)
		throws MonitoringException {

		return getMaxTimeByPortlet(
			portletId, _serverStatisticsHelper.getCompanyStatistics(companyId));
	}

	@Override
	public long getMaxTimeByPortlet(String portletId, String webId)
		throws MonitoringException {

		return getMaxTimeByPortlet(
			portletId, _serverStatisticsHelper.getCompanyStatistics(webId));
	}

	@Override
	public long getMinTime() {
		long minTime = 0;

		for (CompanyStatistics companyStatistics :
				_serverStatisticsHelper.getCompanyStatisticsSet()) {

			minTime = _getMinTime(
				minTime, getMinTimeByCompany(companyStatistics));
		}

		return minTime;
	}

	@Override
	public long getMinTimeByCompany(long companyId) throws MonitoringException {
		return getMinTimeByCompany(
			_serverStatisticsHelper.getCompanyStatistics(companyId));
	}

	@Override
	public long getMinTimeByCompany(String webId) throws MonitoringException {
		return getMinTimeByCompany(
			_serverStatisticsHelper.getCompanyStatistics(webId));
	}

	@Override
	public long getMinTimeByPortlet(String portletId)
		throws MonitoringException {

		long minTime = 0;

		for (RequestStatistics requestStatistics :
				_getRequestStatisticsList(portletId)) {

			minTime = _getMinTime(minTime, requestStatistics.getMinTime());
		}

		return minTime;
	}

	@Override
	public long getMinTimeByPortlet(String portletId, long companyId)
		throws MonitoringException {

		return getMinTimeByPortlet(
			portletId, _serverStatisticsHelper.getCompanyStatistics(companyId));
	}

	@Override
	public long getMinTimeByPortlet(String portletId, String webId)
		throws MonitoringException {

		return getMinTimeByPortlet(
			portletId, _serverStatisticsHelper.getCompanyStatistics(webId));
	}

	@Override
	public long getRequestCount() {
		long requestCount = 0;

		for (CompanyStatistics companyStatistics :
				_serverStatisticsHelper.getCompanyStatisticsSet()) {

			requestCount += getRequestCountByCompany(companyStatistics);
		}

		return requestCount;
	}

	@Override
	public long getRequestCountByCompany(long companyId)
		throws MonitoringException {

		return getRequestCountByCompany(
			_serverStatisticsHelper.getCompanyStatistics(companyId));
	}

	@Override
	public long getRequestCountByCompany(String webId)
		throws MonitoringException {

		return getRequestCountByCompany(
			_serverStatisticsHelper.getCompanyStatistics(webId));
	}

	@Override
	public long getRequestCountByPortlet(String portletId)
		throws MonitoringException {

		long requestCount = 0;

		for (RequestStatistics requestStatistics :
				_getRequestStatisticsList(portletId)) {

			requestCount += requestStatistics.getRequestCount();
		}

		return requestCount;
	}

	@Override
	public long getRequestCountByPortlet(String portletId, long companyId)
		throws MonitoringException {

		return getRequestCountByPortlet(
			portletId, _serverStatisticsHelper.getCompanyStatistics(companyId));
	}

	@Override
	public long getRequestCountByPortlet(String portletId, String webId)
		throws MonitoringException {

		return getRequestCountByPortlet(
			portletId, _serverStatisticsHelper.getCompanyStatistics(webId));
	}

	@Override
	public long getSuccessCount() {
		long successCount = 0;

		for (CompanyStatistics companyStatistics :
				_serverStatisticsHelper.getCompanyStatisticsSet()) {

			successCount += getSuccessCountByCompany(companyStatistics);
		}

		return successCount;
	}

	@Override
	public long getSuccessCountByCompany(long companyId)
		throws MonitoringException {

		return getSuccessCountByCompany(
			_serverStatisticsHelper.getCompanyStatistics(companyId));
	}

	@Override
	public long getSuccessCountByCompany(String webId)
		throws MonitoringException {

		return getSuccessCountByCompany(
			_serverStatisticsHelper.getCompanyStatistics(webId));
	}

	@Override
	public long getSuccessCountByPortlet(String portletId)
		throws MonitoringException {

		long successCount = 0;

		for (RequestStatistics requestStatistics :
				_getRequestStatisticsList(portletId)) {

			successCount += requestStatistics.getSuccessCount();
		}

		return successCount;
	}

	@Override
	public long getSuccessCountByPortlet(String portletId, long companyId)
		throws MonitoringException {

		return getSuccessCountByPortlet(
			portletId, _serverStatisticsHelper.getCompanyStatistics(companyId));
	}

	@Override
	public long getSuccessCountByPortlet(String portletId, String webId)
		throws MonitoringException {

		return getSuccessCountByPortlet(
			portletId, _serverStatisticsHelper.getCompanyStatistics(webId));
	}

	@Override
	public long getTimeoutCount() {
		long timeoutCount = 0;

		for (CompanyStatistics companyStatistics :
				_serverStatisticsHelper.getCompanyStatisticsSet()) {

			timeoutCount += getTimeoutCountByCompany(companyStatistics);
		}

		return timeoutCount;
	}

	@Override
	public long getTimeoutCountByCompany(long companyId)
		throws MonitoringException {

		return getTimeoutCountByCompany(
			_serverStatisticsHelper.getCompanyStatistics(companyId));
	}

	@Override
	public long getTimeoutCountByCompany(String webId)
		throws MonitoringException {

		return getTimeoutCountByCompany(
			_serverStatisticsHelper.getCompanyStatistics(webId));
	}

	@Override
	public long getTimeoutCountByPortlet(String portletId)
		throws MonitoringException {

		long timeoutCount = 0;

		for (RequestStatistics requestStatistics :
				_getRequestStatisticsList(portletId)) {

			timeoutCount += requestStatistics.getTimeoutCount();
		}

		return timeoutCount;
	}

	@Override
	public long getTimeoutCountByPortlet(String portletId, long companyId)
		throws MonitoringException {

		return getTimeoutCountByPortlet(
			portletId, _serverStatisticsHelper.getCompanyStatistics(companyId));
	}

	@Override
	public long getTimeoutCountByPortlet(String portletId, String webId)
		throws MonitoringException {

		return getTimeoutCountByPortlet(
			portletId, _serverStatisticsHelper.getCompanyStatistics(webId));
	}

	protected long getAverageTimeByCompany(
		CompanyStatistics companyStatistics) {

		return _getAverageTime(
			companyStatistics.getRequestStatisticsSet(_portletRequestType));
	}

	protected long getErrorCountByCompany(CompanyStatistics companyStatistics) {
		long errorCount = 0;

		for (RequestStatistics requestStatistics :
				companyStatistics.getRequestStatisticsSet(
					_portletRequestType)) {

			errorCount += requestStatistics.getErrorCount();
		}

		return errorCount;
	}

	protected long getErrorCountByPortlet(
			String portletId, CompanyStatistics companyStatistics)
		throws MonitoringException {

		RequestStatistics requestStatistics =
			companyStatistics.getRequestStatistics(
				portletId, _portletRequestType);

		return requestStatistics.getErrorCount();
	}

	protected long getMaxTimeByCompany(CompanyStatistics companyStatistics) {
		long maxTime = 0;

		for (RequestStatistics requestStatistics :
				companyStatistics.getRequestStatisticsSet(
					_portletRequestType)) {

			maxTime = Math.max(maxTime, requestStatistics.getMaxTime());
		}

		return maxTime;
	}

	protected long getMaxTimeByPortlet(
			String portletId, CompanyStatistics companyStatistics)
		throws MonitoringException {

		RequestStatistics requestStatistics =
			companyStatistics.getRequestStatistics(
				portletId, _portletRequestType);

		return Math.max(0, requestStatistics.getMaxTime());
	}

	protected long getMinTimeByCompany(CompanyStatistics companyStatistics) {
		long minTime = 0;

		for (RequestStatistics requestStatistics :
				companyStatistics.getRequestStatisticsSet(
					_portletRequestType)) {

			minTime = _getMinTime(minTime, requestStatistics.getMinTime());
		}

		return minTime;
	}

	protected long getMinTimeByPortlet(
			String portletId, CompanyStatistics companyStatistics)
		throws MonitoringException {

		RequestStatistics requestStatistics =
			companyStatistics.getRequestStatistics(
				portletId, _portletRequestType);

		return requestStatistics.getMinTime();
	}

	protected long getRequestCountByCompany(
		CompanyStatistics companyStatistics) {

		long requestCount = 0;

		for (RequestStatistics requestStatistics :
				companyStatistics.getRequestStatisticsSet(
					_portletRequestType)) {

			requestCount += requestStatistics.getRequestCount();
		}

		return requestCount;
	}

	protected long getRequestCountByPortlet(
			String portletId, CompanyStatistics companyStatistics)
		throws MonitoringException {

		RequestStatistics requestStatistics =
			companyStatistics.getRequestStatistics(
				portletId, _portletRequestType);

		return requestStatistics.getRequestCount();
	}

	protected long getSuccessCountByCompany(
		CompanyStatistics companyStatistics) {

		long successCount = 0;

		for (RequestStatistics requestStatistics :
				companyStatistics.getRequestStatisticsSet(
					_portletRequestType)) {

			successCount += requestStatistics.getSuccessCount();
		}

		return successCount;
	}

	protected long getSuccessCountByPortlet(
			String portletId, CompanyStatistics companyStatistics)
		throws MonitoringException {

		RequestStatistics requestStatistics =
			companyStatistics.getRequestStatistics(
				portletId, _portletRequestType);

		return requestStatistics.getSuccessCount();
	}

	protected long getTimeoutCountByCompany(
		CompanyStatistics companyStatistics) {

		long timeoutCount = 0;

		for (RequestStatistics requestStatistics :
				companyStatistics.getRequestStatisticsSet(
					_portletRequestType)) {

			timeoutCount += requestStatistics.getTimeoutCount();
		}

		return timeoutCount;
	}

	protected long getTimeoutCountByPortlet(
			String portletId, CompanyStatistics companyStatistics)
		throws MonitoringException {

		RequestStatistics requestStatistics =
			companyStatistics.getRequestStatistics(
				portletId, _portletRequestType);

		return requestStatistics.getTimeoutCount();
	}

	private long _getAverageTime(
		Collection<RequestStatistics> requestStatisticsCollection) {

		long averageTime = 0;
		long count = 0;

		for (RequestStatistics requestStatistics :
				requestStatisticsCollection) {

			if (requestStatistics.getSuccessCount() == 0) {
				continue;
			}

			averageTime += requestStatistics.getAverageTime();

			count++;
		}

		if (count > 0) {
			return averageTime / count;
		}

		return 0;
	}

	private long _getMinTime(long minTime1, long minTime2) {
		if ((minTime1 == 0) || ((minTime2 != 0) && (minTime2 < minTime1))) {
			return minTime2;
		}

		return minTime1;
	}

	private List<RequestStatistics> _getRequestStatisticsList(
		String portletId) {

		return TransformUtil.transform(
			_serverStatisticsHelper.getCompanyStatisticsSet(),
			companyStatistics -> companyStatistics.fetchRequestStatistics(
				portletId, _portletRequestType));
	}

	private final PortletRequestType _portletRequestType;
	private final ServerStatisticsHelper _serverStatisticsHelper;

}