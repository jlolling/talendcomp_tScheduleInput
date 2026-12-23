# Talend Component tScheduleInput
Talend component to produce time series records based on a schedule of the Talend Management Console (TMC).

The parameter **TMC Schedule Trigger (JSON)** takes one trigger of a TMC schedule as JSON (usually from a context variable or a column), e.g.

```json
{
  "type": "WEEKLY",
  "interval": 1,
  "startDate": "2023-07-18",
  "timeZone": "Europe/Berlin",
  "atTimes": {"type": "AT_SPECIFIC_TIMES", "times": ["06:00", "18:30"]},
  "atDays": {"type": "DAY_OF_WEEK", "days": ["MONDAY", "WEDNESDAY"]}
}
```

Supported are the types `DAILY`, `WEEKLY` (`atDays.days`, the week starts with Monday) and `MONTHLY` (`atDays.day`), with `interval` in days, weeks or months.
`atTimes` can be `AT_TIME` (`time`), `AT_SPECIFIC_TIMES` (`times`) or `AT_INTERVALS` (`startTime`, `endTime`, `interval` in minutes).

The component creates one record per start time between **Start Timestamp** (default: now) and **End Timestamp** (default: now), limited by **Max Entries**.
Each record contains the previous and the next start time and the parts of the next start time (minute, hour, day of month, month, day of week, year).
For cron expressions use the component tCronInput.

## Compatibility
The component works with Talend Studio and with [Talaxie](https://talaxie.github.io/) ([talaxie.deilink.fr](https://talaxie.deilink.fr)), the open source alternative to Talend Studio.
