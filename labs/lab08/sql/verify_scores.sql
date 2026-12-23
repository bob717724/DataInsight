SELECT id, name, score FROM datainsight.score_record ORDER BY id;
SELECT COUNT(*) AS n, SUM(score) AS total, ROUND(AVG(score), 2) AS avg_all,
       SUM(score >= 60) AS passed,
       ROUND(AVG(IF(score >= 60, score, NULL)), 2) AS avg_pass
FROM datainsight.score_record;
